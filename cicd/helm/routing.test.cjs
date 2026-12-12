const assert = require('node:assert/strict')
const { execFileSync } = require('node:child_process')
const { resolve } = require('node:path')
const { test } = require('node:test')

const root = resolve(__dirname, '../..')
const profile = ['-f', 'cicd/helm/values-oci-k3s.yaml']
const simulatePrivateValues = ['--set-string', 'app.secretEnv.REDIS_PASSWORD=test-only',
  '--set-string', 'app.configEnv.FRONTEND_URL=https://old.example']

function render(file, shared) {
  const values = shared ? [...profile, '-f', 'cicd/helm/values-oci-routing.yaml'] : profile
  return execFileSync('helm', ['template', 'callog', 'cicd/helm', '-n', 'callog',
    ...values, ...simulatePrivateValues, '-s', 'templates/' + file + '.yaml',
  ], { cwd: root, encoding: 'utf8' }).replaceAll('\r\n', '\n')
}

test('the shared API hostname owns only the Callog prefix', () => {
  const ingress = render('ingress', true)
  const sharedHost = ingress.split('- host: "api.lumisia.dev"')[1].split('  tls:')[0]
  assert.deepEqual([...sharedHost.matchAll(/- path: "([^"]+)"/g)].map(match => match[1]), ['/callog/api'])
  assert.match(sharedHost, /pathType: Prefix/)
  assert.match(ingress, /secretName: lumisia-origin-tls/)
  const web = render('web', true)
  assert.match(web, /CALLOG_API_BASE_URL = "https:\/\/api\.lumisia\.dev\/callog\/api"/)
  assert.match(web, /location \/callog\/api\/ \{\s*proxy_pass http:\/\/callog-app:8083\/;/)
  assert.match(web, /location \^~ \/callog\/api\/actuator \{ return 404;/)
  const app = render('app-deployment', true)
  assert.match(app, /name: FRONTEND_URL\s+value: "https:\/\/callog\.lumisia\.dev"/)
  assert.match(app, /name: REFRESH_COOKIE_PATH\s+value: "\/callog\/api\/auth"/)
})

test('standalone OCI profile serves callog.lumisia.dev with a same-origin API', () => {
  const ingress = render('ingress', false)
  assert.match(ingress, /host: "callog\.lumisia\.dev"/)
  assert.match(ingress, /secretName: lumisia-origin-tls/)
  assert.match(ingress, /from-to-www-redirect: "false"/)
  const web = render('web', false)
  assert.match(web, /server_name callog\.lumisia\.dev;/)
  assert.match(web, /CALLOG_API_BASE_URL = "\/api"/)
  // The node certbot directory is retired; cert-manager issues the origin certificate.
  assert.doesNotMatch(web, /- name: acme$|hostPath:/m)
})

test('no profile renders the retired magamcallog.kro.kr domain', () => {
  for (const shared of [false, true]) {
    const manifest = execFileSync('helm', ['template', 'callog', 'cicd/helm', '-n', 'callog',
      ...profile, ...(shared ? ['-f', 'cicd/helm/values-oci-routing.yaml'] : []),
      '--set-string', 'app.secretEnv.REDIS_PASSWORD=test-only',
    ], { cwd: root, encoding: 'utf8' })
    assert.doesNotMatch(manifest, /kro\.kr|callog-demo\/acme/, shared ? 'shared' : 'standalone')
  }
})
