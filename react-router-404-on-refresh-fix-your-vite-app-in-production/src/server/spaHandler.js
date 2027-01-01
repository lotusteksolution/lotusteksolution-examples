import fs from 'node:fs';
import path from 'node:path';

const STATIC_EXT_PATTERN =
  /\.(js|mjs|css|map|png|jpg|jpeg|gif|svg|ico|webp|woff2?|ttf|json|txt|xml)$/i;

const CONTENT_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.ico': 'image/x-icon',
  '.txt': 'text/plain; charset=utf-8',
};

export function createSpaHandler(distDir) {
  const rootDir = path.resolve(distDir);
  const indexFile = path.join(rootDir, 'index.html');

  return function spaHandler(req, res) {
    const url = new URL(req.url || '/', 'http://localhost');
    const pathname = decodeURIComponent(url.pathname);
    const candidate = path.resolve(rootDir, `.${pathname}`);

    // Prevent directory traversal outside distDir
    if (!candidate.startsWith(rootDir)) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Not Found');
      return;
    }

    const isAssetPath = pathname.startsWith('/assets/');
    const isApiPath = pathname.startsWith('/api/');
    const isStaticFile = STATIC_EXT_PATTERN.test(pathname);

    if (fs.existsSync(candidate) && fs.statSync(candidate).isFile()) {
      const ext = path.extname(candidate).toLowerCase();
      const cacheControl = isAssetPath
        ? 'public, max-age=31536000, immutable'
        : candidate === indexFile
          ? 'no-cache'
          : 'public, max-age=3600';

      res.writeHead(200, {
        'Content-Type': CONTENT_TYPES[ext] || 'application/octet-stream',
        'Cache-Control': cacheControl,
      });
      res.end(fs.readFileSync(candidate));
      return;
    }

    // Missing assets and API paths must return a real 404, never index.html
    if (isAssetPath || isApiPath || isStaticFile) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Not Found');
      return;
    }

    // All remaining deep links fall back to index.html so React Router takes over
    res.writeHead(200, {
      'Content-Type': 'text/html; charset=utf-8',
      'Cache-Control': 'no-cache',
    });
    res.end(fs.readFileSync(indexFile));
  };
}

export function compileVercelRewriteSource(source) {
  // Translates Vercel's /:param(regex) syntax into an anchored RegExp
  const pattern = source.replace(/:([a-zA-Z0-9_]+)\((.+)\)$/, '($2)');
  return new RegExp(`^${pattern}$`);
}
