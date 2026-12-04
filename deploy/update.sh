#!/usr/bin/env bash
# Run on the VM, inside the copied bundle folder, to update a site that vm-setup.sh already set up: loads the new image,
# applies the app manifests for HOST (a new domain is fine), restarts the app and runs the public smoke test.
# It does not touch the database or the secrets, so nothing has to be typed again.
#
# Usage:   HOST=triagetag.dev ./update.sh
set -euo pipefail
cd "$(dirname "$0")"

HOST="${HOST:-}"
[[ "$HOST" =~ ^[a-z0-9.-]+$ && "$HOST" == *[a-z]* && "$HOST" == *.* ]] \
  || { echo "set HOST to the site's DNS name, e.g. HOST=triagetag.dev" >&2; exit 1; }
kubectl() { sudo k3s kubectl "$@"; }

echo "1/4 Loading the new image (about a minute)..."
gunzip -c triage-image.tar.gz | sudo k3s ctr images import - >/dev/null

echo "2/4 Applying the app manifests for $HOST..."
sed "s/triage\.example\.com/$HOST/g" k3s/30-app.yaml > /tmp/30-app.yaml
kubectl apply -f /tmp/30-app.yaml

echo "3/4 Restarting the app on the new image..."
kubectl -n triage rollout restart deployment/triage-app
kubectl -n triage rollout status deployment/triage-app --timeout=600s

echo "4/4 Waiting for https://$HOST (the first request also fetches the certificate)..."
code=""
for _ in $(seq 1 60); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "https://$HOST/actuator/health" || true)
  [ "$code" = "200" ] && break
  sleep 5
done
if [ "$code" != "200" ]; then
  echo "https://$HOST/actuator/health did not answer 200 (last: ${code:-none}). Check that $HOST points at this VM, and:" >&2
  echo "  sudo k3s kubectl -n kube-system logs deploy/traefik | tail -30" >&2
  exit 1
fi
mkdir -p src/test/resources/github && cp fixtures/webhook-issues-opened.json src/test/resources/github/
# The smoke test signs a test webhook and makes an admin call, so it needs the app's own two secrets. Read them from the
# Kubernetes Secret on this VM (never printed, never written to disk) instead of asking for them again.
secret() { kubectl -n triage get secret triage-secrets -o "jsonpath={.data.$1}" | base64 -d; }
GITHUB_WEBHOOK_SECRET=$(secret GITHUB_WEBHOOK_SECRET) TRIAGE_ADMIN_TOKEN=$(secret TRIAGE_ADMIN_TOKEN) PUBLIC=1 BASE_URL="https://$HOST" python3 -I scripts/smoke-test.py

# The smoke test leaves one test issue (and its report) in Codertocat/Hello-World, which would show on the public Reports
# list. Remove it, its outbox row and its delivery ids (numbers 800000-899999 are only ever used by the smoke test).
kubectl -n triage exec -i postgres-0 -- psql -U copilot -d triage -q -v ON_ERROR_STOP=1 <<'SQL'
BEGIN;
DELETE FROM issue WHERE repo = 'Codertocat/Hello-World' AND number BETWEEN 800000 AND 899999;
DELETE FROM outbox_event WHERE message_key LIKE 'Codertocat/Hello-World#8_____';
DELETE FROM webhook_delivery WHERE repo = 'Codertocat/Hello-World';
COMMIT;
SQL
echo "Removed the smoke test's test issue from the public data."
echo
echo "Done: https://$HOST. Set the GitHub App's webhook URL to https://$HOST/webhooks/github"
