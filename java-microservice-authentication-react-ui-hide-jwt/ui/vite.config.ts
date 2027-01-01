import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

const gateway = { target: "http://localhost:8080", changeOrigin: false };

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      "/api": gateway,
      "/bff": gateway,
      "/oauth2": gateway,
      "/login/oauth2": gateway,
      "/logout": gateway,
    },
  },
  test: {
    environment: "jsdom",
  },
});
