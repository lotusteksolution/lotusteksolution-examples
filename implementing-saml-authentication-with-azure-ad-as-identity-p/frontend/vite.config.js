import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";

// changeOrigin: false keeps "Host: localhost:5173", so Spring builds the ACS URL for this port.
const backend = { target: "http://localhost:8080", changeOrigin: false };

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      "/api": backend,
      "/saml2": backend,
      "/login": backend,
      "/logout": backend,
    },
  },
  test: {
    environment: "jsdom",
    setupFiles: "./src/setupTests.js",
  },
});
