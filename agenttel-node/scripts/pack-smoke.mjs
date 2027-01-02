// Installs the packed tarball into a fresh project and checks it under plain Node:
//   1. ESM:  import('@agenttel/node')
//   2. CJS:  require('@agenttel/node')
//   3. A real Express and Fastify server with OTel instrumentation gets enriched server spans.
//
// Usage: node scripts/pack-smoke.mjs [--otel2] [path/to/agenttel-node-x.y.z.tgz]
// Without a tarball the package is packed first (run `npm run build` before).
// The OpenTelemetry packages come from devDependencies (the 1.x line), or with --otel2 from the 2.x pins below.
import { execFileSync } from 'node:child_process';
import { copyFileSync, mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const pkgRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const work = mkdtempSync(path.join(tmpdir(), 'agenttel-node-smoke-'));
const sh = (cmd, args, opts = {}) =>
  execFileSync(cmd, args, { cwd: work, encoding: 'utf-8', stdio: ['ignore', 'pipe', 'inherit'], ...opts });

const args = process.argv.slice(2);
const otel2 = args.includes('--otel2');
const tarballArg = args.find((a) => a !== '--otel2');
let tarball = tarballArg && path.resolve(tarballArg);
if (!tarball) {
  const name = sh('npm', ['pack', '--silent', '--pack-destination', work], { cwd: pkgRoot }).trim().split('\n').pop();
  tarball = path.join(work, name);
}
console.log(`smoke: ${path.basename(tarball)} on node ${process.version}${otel2 ? ' with OpenTelemetry JS 2.x' : ''} in ${work}`);

const devDeps = JSON.parse(readFileSync(path.join(pkgRoot, 'package.json'), 'utf-8')).devDependencies;
// OpenTelemetry JS 2.x, which the sdk-trace-node peer range also accepts; @opentelemetry/api stays 1.x in both
const otel2Pins = {
  '@opentelemetry/api': '^1.9.0',
  '@opentelemetry/sdk-trace-node': '^2.12.0',
  '@opentelemetry/sdk-trace-base': '^2.12.0',
  '@opentelemetry/resources': '^2.12.0',
  '@opentelemetry/instrumentation': '^0.223.3',
  '@opentelemetry/instrumentation-http': '^0.223.3',
  '@opentelemetry/instrumentation-express': '^0.71.1',
};
const pin = (name) => `${name}@${(otel2 && otel2Pins[name]) || devDeps[name]}`;
writeFileSync(path.join(work, 'package.json'), JSON.stringify({ name: 'smoke', private: true }));
sh('npm', [
  'install', '--no-audit', '--no-fund', '--loglevel=error', tarball,
  pin('@opentelemetry/api'), pin('@opentelemetry/sdk-trace-node'), pin('@opentelemetry/sdk-trace-base'),
  pin('@opentelemetry/resources'), pin('@opentelemetry/instrumentation'),
  pin('@opentelemetry/instrumentation-http'), pin('@opentelemetry/instrumentation-express'),
  pin('express'), pin('fastify'),
]);

const check = "if (typeof m.AgentTelEngine !== 'function' || typeof m.expressMiddleware !== 'function') throw new Error('missing exports')";
sh(process.execPath, ['--input-type=module', '-e', `const m = await import('@agenttel/node'); ${check}; console.log('ESM import ok')`], { stdio: 'inherit' });
sh(process.execPath, ['-e', `const m = require('@agenttel/node'); ${check}; console.log('CJS require ok')`], { stdio: 'inherit' });

copyFileSync(path.join(pkgRoot, 'tests/integration/server.cjs'), path.join(work, 'server.cjs'));
copyFileSync(path.join(pkgRoot, 'tests/integration/agenttel.yml'), path.join(work, 'agenttel.yml'));
for (const framework of ['express', 'fastify']) {
  const spans = JSON.parse(sh(process.execPath, ['server.cjs', framework, 'agenttel.yml']));
  const span = spans.find((s) => s.route === '/api/payments');
  const a = span?.attributes ?? {};
  if (a['agenttel.baseline.latency_p50_ms'] !== 45 || a['agenttel.decision.retryable'] !== true || a['agenttel.topology.team'] !== 'payments-platform') {
    throw new Error(`${framework}: server span not enriched: ${JSON.stringify(spans)}`);
  }
  console.log(`${framework}: server span enriched (p50=45, retryable=true, team=payments-platform)`);
}
console.log('smoke: OK');
