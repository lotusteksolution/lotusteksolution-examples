// @vitest-environment node
import fs from 'node:fs';
import http from 'node:http';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { compileVercelRewriteSource, createSpaHandler } from '../server/spaHandler';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const projectRoot = path.resolve(__dirname, '../..');

describe('production deployment configs', () => {
  it('rewrites SPA routes in vercel.json while excluding missing assets and API paths', () => {
    const vercelConfig = JSON.parse(
      fs.readFileSync(path.join(projectRoot, 'vercel.json'), 'utf-8'),
    );

    expect(vercelConfig.rewrites).toHaveLength(1);
    const [rule] = vercelConfig.rewrites;
    expect(rule.source).toBeTruthy();
    expect(rule.destination).toBe('/index.html');

    const matcher = compileVercelRewriteSource(rule.source);

    // Deep links and dotted SPA routes must rewrite to /index.html
    expect(matcher.test('/')).toBe(true);
    expect(matcher.test('/dashboard')).toBe(true);
    expect(matcher.test('/projects/42/settings')).toBe(true);
    expect(matcher.test('/users/jane.doe')).toBe(true);
    expect(matcher.test('/api-keys')).toBe(true);

    // Missing assets and API calls must NOT rewrite to /index.html
    expect(matcher.test('/assets/index-old123.js')).toBe(false);
    expect(matcher.test('/api/projects')).toBe(false);
    expect(matcher.test('/favicon.ico')).toBe(false);
    expect(matcher.test('/images/missing.png')).toBe(false);
  });

  it('keeps Vite base absolute and wires the Nginx template in Dockerfile', () => {
    const viteConfig = fs.readFileSync(path.join(projectRoot, 'vite.config.js'), 'utf-8');
    const dockerfile = fs.readFileSync(path.join(projectRoot, 'Dockerfile'), 'utf-8');

    expect(viteConfig).toContain("base: '/'");
    expect(dockerfile).toContain('COPY docker/default.conf.template /etc/nginx/templates/default.conf.template');
    expect(dockerfile).toContain('COPY --from=build /app/dist /usr/share/nginx/html');
  });

  it('configures nginx.conf and Docker template to return 404 for missing assets', () => {
    const nginxConf = fs.readFileSync(path.join(projectRoot, 'nginx.conf'), 'utf-8');
    const dockerTemplate = fs.readFileSync(
      path.join(projectRoot, 'docker/default.conf.template'),
      'utf-8',
    );

    for (const conf of [nginxConf, dockerTemplate]) {
      expect(conf).toContain('location ^~ /assets/');
      expect(conf).toContain('try_files $uri =404;');
      expect(conf).toContain('location = /index.html');
      expect(conf).toContain('add_header Cache-Control "no-cache";');
      expect(conf).toContain('try_files $uri /index.html;');
      expect(conf).not.toContain('try_files $uri $uri/ /index.html;');
    }

    expect(dockerTemplate).toContain('listen ${PORT};');
    expect(dockerTemplate).toContain('location = /healthz');
  });
});

describe('asset-safe SPA fallback server behavior', () => {
  let server;
  let baseUrl;
  let tempDist;

  beforeAll(async () => {
    tempDist = fs.mkdtempSync(path.join(os.tmpdir(), 'vite-spa-dist-'));
    fs.mkdirSync(path.join(tempDist, 'assets'));
    fs.writeFileSync(
      path.join(tempDist, 'index.html'),
      '<!doctype html><html><body><div id="root"></div><script type="module" src="/assets/index-abc123.js"></script></body></html>',
    );
    fs.writeFileSync(
      path.join(tempDist, 'assets', 'index-abc123.js'),
      'console.log("app loaded");',
    );

    server = http.createServer(createSpaHandler(tempDist));
    await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
    const { port } = server.address();
    baseUrl = `http://127.0.0.1:${port}`;
  });

  afterAll(async () => {
    await new Promise((resolve) => server.close(resolve));
    fs.rmSync(tempDist, { recursive: true, force: true });
  });

  it('returns 200 index.html with no-cache when refreshing nested routes', async () => {
    const res = await fetch(`${baseUrl}/projects/42/settings`);
    expect(res.status).toBe(200);
    expect(res.headers.get('content-type')).toContain('text/html');
    expect(res.headers.get('cache-control')).toBe('no-cache');
    expect(await res.text()).toContain('<div id="root"></div>');
  });

  it('returns 200 index.html for dotted SPA routes like /users/jane.doe', async () => {
    const res = await fetch(`${baseUrl}/users/jane.doe`);
    expect(res.status).toBe(200);
    expect(res.headers.get('content-type')).toContain('text/html');
  });

  it('serves existing hashed Vite assets with immutable caching', async () => {
    const res = await fetch(`${baseUrl}/assets/index-abc123.js`);
    expect(res.status).toBe(200);
    expect(res.headers.get('content-type')).toContain('text/javascript');
    expect(res.headers.get('cache-control')).toBe('public, max-age=31536000, immutable');
  });

  it('returns a real 404 for missing /assets/ chunks instead of index.html', async () => {
    const res = await fetch(`${baseUrl}/assets/stale-chunk-999.js`);
    expect(res.status).toBe(404);
    expect(res.headers.get('content-type')).not.toContain('text/html');
  });

  it('returns a real 404 for missing static files and /api/ endpoints', async () => {
    const imgRes = await fetch(`${baseUrl}/images/missing.png`);
    expect(imgRes.status).toBe(404);

    const apiRes = await fetch(`${baseUrl}/api/projects`);
    expect(apiRes.status).toBe(404);
  });
});
