package com.saisanketh.triage.deploy;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks deploy/k3s/*.yaml without a cluster (kubectl isn't installed on the build machine): the files parse, every object
 * is in the "triage" namespace, every secret key the app reads exists in the template, the template holds only
 * placeholders, and the app image tag matches the Maven project version.
 */
class K3sManifestsTest {

    private static final Path DIR = Path.of("deploy/k3s");

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> objects(String fileName) throws IOException {
        List<Map<String, Object>> docs = new ArrayList<>();
        for (Object doc : new Yaml().loadAll(Files.readString(DIR.resolve(fileName)))) {
            if (doc != null) {
                docs.add((Map<String, Object>) doc);
            }
        }
        return docs;
    }

    private static List<Map<String, Object>> allObjects() throws IOException {
        List<Map<String, Object>> all = new ArrayList<>();
        try (Stream<Path> files = Files.list(DIR)) {
            for (Path f : files.filter(p -> p.toString().endsWith(".yaml")).sorted().toList()) {
                all.addAll(objects(f.getFileName().toString()));
            }
        }
        return all;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object o) {
        return (Map<String, Object>) o;
    }

    @Test
    void everyObjectParsesAndLivesInTheTriageNamespace() throws IOException {
        List<Map<String, Object>> all = allObjects();

        assertThat(all).extracting(o -> o.get("kind")).contains("Namespace", "StatefulSet", "Deployment", "Service",
                "Ingress", "Secret", "CronJob", "PersistentVolumeClaim");
        for (Map<String, Object> o : all) {
            Map<String, Object> metadata = map(o.get("metadata"));
            if (!"Namespace".equals(o.get("kind"))) {
                assertThat(metadata.get("namespace")).as(o.get("kind") + " " + metadata.get("name")).isEqualTo("triage");
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void theAppOnlyReadsSecretKeysThatTheTemplateHasAndTheImageMatchesThePom() throws IOException {
        Map<String, Object> secret = objects("secret.example.yaml").get(0);
        Set<String> templateKeys = map(secret.get("stringData")).keySet();

        Map<String, Object> deployment = objects("30-app.yaml").stream()
                .filter(o -> "Deployment".equals(o.get("kind"))).findFirst().orElseThrow();
        Map<String, Object> container = (Map<String, Object>) ((List<Object>) map(map(map(deployment.get("spec"))
                .get("template")).get("spec")).get("containers")).get(0);
        Set<String> usedKeys = new HashSet<>();
        for (Object e : (List<Object>) container.get("env")) {
            Object from = map(e).get("valueFrom");
            if (from != null) {
                usedKeys.add((String) map(map(from).get("secretKeyRef")).get("key"));
            }
        }
        assertThat(templateKeys).containsAll(usedKeys);

        String pom = Files.readString(Path.of("pom.xml"));
        String version = pom.split("<artifactId>issue-triage-assistant</artifactId>")[1].split("<version>")[1].split("<")[0];
        assertThat(container.get("image")).isEqualTo("docker.io/library/issue-triage-assistant:" + version);
    }

    @Test
    void theSecretTemplateHoldsPlaceholdersOnly() throws IOException {
        Map<String, Object> secret = objects("secret.example.yaml").get(0);
        for (Map.Entry<String, Object> e : map(secret.get("stringData")).entrySet()) {
            String value = String.valueOf(e.getValue());
            assertThat(value).as(e.getKey()).matches("change-me.*|github_pat_\\.\\.\\.|sk-ant-\\.\\.\\.|123456");
        }
        assertThat(Files.exists(DIR.resolve("secret.yaml"))).as("a filled-in secret must never be in the repo").isFalse();
    }

    @Test
    @SuppressWarnings("unchecked")
    void everyIngressRoutesOnlyPublicPathsAndTheMainOneIsHttpsOnly() throws IOException {
        List<Map<String, Object>> ingresses = objects("30-app.yaml").stream()
                .filter(o -> "Ingress".equals(o.get("kind"))).toList();
        assertThat(ingresses).hasSize(2);   // HTTPS + the http -> https redirect
        for (Map<String, Object> ingress : ingresses) {
            List<Object> rules = (List<Object>) map(ingress.get("spec")).get("rules");
            assertThat(map(rules.get(0)).get("host")).isEqualTo("triage.example.com");   // vm-setup.sh replaces it
            List<Object> paths = (List<Object>) map(map(rules.get(0)).get("http")).get("paths");
            List<String> routed = paths.stream().map(p -> (String) map(p).get("path")).toList();

            assertThat(routed).containsExactlyInAnyOrder("/webhooks/github", "/", "/index.html", "/app.html", "/guide.html",
                    "/theme.css", "/theme.js", "/favicon.svg", "/reports", "/repos", "/settings", "/visits", "/actuator/health");
            assertThat(routed).noneMatch(p -> p.startsWith("/backfill") || p.startsWith("/eval") || p.startsWith("/embeddings")
                    || p.startsWith("/docs") || p.startsWith("/repo-jobs") || p.startsWith("/actuator/prometheus"));
        }
        Map<String, String> https = (Map<String, String>) map(ingresses.get(0).get("metadata")).get("annotations");
        assertThat(https).containsEntry("traefik.ingress.kubernetes.io/router.entrypoints", "websecure")
                .containsEntry("traefik.ingress.kubernetes.io/router.tls.certresolver", "le");
        assertThat(map(ingresses.get(0).get("spec")).get("tls")).isNotNull();
        Map<String, String> redirect = (Map<String, String>) map(ingresses.get(1).get("metadata")).get("annotations");
        assertThat(redirect).containsEntry("traefik.ingress.kubernetes.io/router.entrypoints", "web")
                .containsEntry("traefik.ingress.kubernetes.io/router.middlewares", "triage-redirect-https@kubernetescrd");
    }

    @Test
    @SuppressWarnings("unchecked")
    void theNightlyBackupDumpsWithTheServersOwnVersionOneAtATimeAndKeepsAWeek() throws IOException {
        List<Map<String, Object>> backup = objects("40-backup.yaml");
        Map<String, Object> cronJob = backup.stream().filter(o -> "CronJob".equals(o.get("kind"))).findFirst().orElseThrow();
        Map<String, Object> spec = map(cronJob.get("spec"));
        assertThat(spec.get("schedule")).isEqualTo("30 2 * * *");
        assertThat(spec.get("timeZone")).isEqualTo("Asia/Kolkata");
        assertThat(spec.get("concurrencyPolicy")).isEqualTo("Forbid");

        Map<String, Object> pod = map(map(map(map(spec.get("jobTemplate")).get("spec")).get("template")).get("spec"));
        Map<String, Object> container = (Map<String, Object>) ((List<Object>) pod.get("containers")).get(0);
        Map<String, Object> postgres = objects("10-postgres.yaml").stream()
                .filter(o -> "StatefulSet".equals(o.get("kind"))).findFirst().orElseThrow();
        Map<String, Object> pgContainer = (Map<String, Object>) ((List<Object>) map(map(map(postgres.get("spec"))
                .get("template")).get("spec")).get("containers")).get(0);
        assertThat(container.get("image")).as("pg_dump must match the server's version").isEqualTo(pgContainer.get("image"));

        Set<String> templateKeys = map(objects("secret.example.yaml").get(0).get("stringData")).keySet();
        for (Object e : (List<Object>) container.get("env")) {
            Object from = map(e).get("valueFrom");
            if (from != null) {
                assertThat(templateKeys).contains((String) map(map(from).get("secretKeyRef")).get("key"));
            }
        }
        String script = String.join("\n", (List<String>) container.get("args"));
        assertThat(script).contains("pg_dump --format=custom", "mv \"$file.part\" \"$file\"", "-mtime +\"$((KEEP_DAYS - 1))\"");

        String claim = (String) map(map(map(((List<Object>) pod.get("volumes")).get(0)).get("persistentVolumeClaim"))).get("claimName");
        assertThat(backup).anyMatch(o -> "PersistentVolumeClaim".equals(o.get("kind"))
                && claim.equals(map(o.get("metadata")).get("name")));
    }

    @Test
    void vmSetupCreatesEverySecretKeyFromTheEnvironmentAndBundlesNoSecretFile() throws IOException {
        String setup = Files.readString(Path.of("deploy/vm-setup.sh"));
        for (String key : map(objects("secret.example.yaml").get(0).get("stringData")).keySet()) {
            assertThat(setup).as("vm-setup.sh sets " + key).contains("\"" + key + "=$");
        }
        assertThat(setup).contains("--from-env-file=/dev/stdin");          // values go through stdin, not the command line
        String bundle = Files.readString(Path.of("deploy/bundle.sh"));
        assertThat(bundle).contains("rm -f \"$out/k3s/secret.yaml\"");
        // Test repositories are left out of the public copy (deleted after the restore, never from the local database).
        assertThat(bundle).contains("SaiSankethG/triage-sandbox", "hidden-repos.txt");
        assertThat(setup).contains("done < hidden-repos.txt", "DELETE FROM issue WHERE lower(repo) = lower(:'repo');");
    }

    @Test
    void bothHttpsOptionsExist() throws IOException {
        String letsEncrypt = Files.readString(Path.of("deploy/https/letsencrypt.yaml"));
        assertThat(letsEncrypt).contains("kind: HelmChartConfig", "certificatesresolvers.le.acme.httpchallenge.entrypoint=web");
        List<Map<String, Object>> tunnel = new ArrayList<>();
        for (Object doc : new Yaml().loadAll(Files.readString(Path.of("deploy/https/cloudflare-tunnel.yaml")))) {
            tunnel.add(map(doc));
        }
        assertThat(tunnel).extracting(o -> o.get("kind")).containsExactly("Deployment");
        assertThat(map(tunnel.get(0).get("metadata")).get("namespace")).isEqualTo("triage");
        assertThat(Files.readString(Path.of("deploy/https/cloudflare-tunnel.yaml")))
                .contains("cloudflare/cloudflared:2025.11.1", "traefik.kube-system.svc.cluster.local:443");
    }
}
