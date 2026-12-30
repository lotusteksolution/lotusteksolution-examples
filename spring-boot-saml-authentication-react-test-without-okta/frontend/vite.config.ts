import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

// changeOrigin: false keeps "Host: localhost:5173", so Spring builds SAML URLs the browser can reach
const backend = { target: 'http://localhost:8080', changeOrigin: false };

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': backend,
      '/saml2': backend,
      '/login/saml2': backend,
      '/logout': backend,
    },
  },
  test: {
    environment: 'jsdom',
    globals: true,
  },
});
