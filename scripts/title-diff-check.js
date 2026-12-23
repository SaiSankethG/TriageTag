// Tests the "What's different" title comparison in app.html: `node scripts/title-diff-check.js`.
// Plain Node, no packages. It runs the code between the TITLE_DIFF_START and TITLE_DIFF_END markers, so the page and the
// test can't drift apart. Prints one PASS/FAIL line per check and exits 1 if anything failed.
const fs = require('fs');
const path = require('path');

const html = fs.readFileSync(path.join(__dirname, '..', 'src', 'main', 'resources', 'static', 'app.html'), 'utf8');
const code = html.slice(html.indexOf('// TITLE_DIFF_START'), html.indexOf('// TITLE_DIFF_END'));
const { titleDiff } = new Function(code + '\nreturn { titleDiff };')();

let failed = 0;
const check = (ok, what) => { console.log(`${ok ? 'PASS' : 'FAIL'}  ${what}`); if (!ok) failed++; };
// A snippet as text with the differing words in [brackets], e.g. "[Role]InvalidationClusterTest".
const show = (snippets) => snippets.map(s => {
  let out = '', at = 0;
  for (const [from, to] of s.marks) { out += s.text.slice(at, from) + '[' + s.text.slice(from, to) + ']'; at = to; }
  return out + s.text.slice(at);
}).join(', ');

// 1. The reader's example (keycloak #55833 vs #35172): one word differs inside a long test name.
let d = titleDiff('Flaky test: org.keycloak.testsuite.cluster.RoleInvalidationClusterTest#crudWithoutFailover',
  'Flaky test: org.keycloak.testsuite.cluster.GroupInvalidationClusterTest#crudWithoutFailover');
check(d.status === 'close', 'Role vs Group test names: shown as "close"');
check(show(d.a) === '[Role]InvalidationClusterTest' && show(d.b) === '[Group]InvalidationClusterTest',
  `Role vs Group: only the class name is shown, with the word marked (${show(d.a)} / ${show(d.b)})`);

// 2. A release-branch copy: same title apart from the branch tag.
d = titleDiff('[3.4.x] Fix NPE in DataSourceBuilder', 'Fix NPE in DataSourceBuilder');
check(d.status === 'close' && show(d.a) === '[[3.4.x]]' && d.b.length === 0, `branch tag only on one side (${show(d.a)})`);

// 3. Identical titles.
check(titleDiff('Upgrade to Gradle 9', 'Upgrade to Gradle 9').status === 'same', 'identical titles: "same"');
check(titleDiff('Upgrade to gradle 9', 'Upgrade to Gradle 9').status === 'same', 'case alone is not a difference');

// 4. Different titles: no box, because highlighting most of the words helps nobody.
check(titleDiff('Accelerate Keycloak\u2019s PQC rollout with a supported opt-in path and a PQC-only pilot',
  'Review what is needed for PQC readiness in Keycloak').status === 'different', 'unrelated titles: "different" (no box)');

// 5. Edge cases: empty or missing titles never throw.
check(titleDiff('', '').status === 'same' && titleDiff(null, 'x').status === 'different', 'empty or missing titles are safe');

// 6. Version numbers count as words: 3.5.0 vs 3.5.1 differ in one place.
d = titleDiff('Startup fails on 3.5.0', 'Startup fails on 3.5.1');
check(d.status === 'close' && show(d.a) === '3.5.[0]' && show(d.b) === '3.5.[1]', `version numbers (${show(d.a)} / ${show(d.b)})`);

if (failed) { console.log(`\n${failed} check(s) failed`); process.exit(1); }
console.log('\nAll title-diff checks passed');
