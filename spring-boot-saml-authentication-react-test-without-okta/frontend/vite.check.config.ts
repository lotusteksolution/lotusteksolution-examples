// For when ports 5173 and 8080 are taken: npm run dev -- --config vite.check.config.ts
// Start the backend with -Dspring-boot.run.arguments=--server.port=18080
import base from './vite.config';

const proxy = base.server!.proxy as Record<string, object>;
const target = 'http://localhost:18080';

export default {
  ...base,
  server: {
    port: 15173,
    strictPort: true,
    proxy: Object.fromEntries(Object.entries(proxy).map(([path, options]) => [path, { ...options, target }])),
  },
};
