import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  build: {
    rollupOptions: { input: ['index.html', 'bench.html'] },
  },
  test: {
    environment: 'happy-dom',
    include: ['tests/**/*.test.js'],
    // Vue's Node build has no Vapor runtime, so tests use the browser build that does.
    alias: [{ find: /^vue$/, replacement: 'vue/dist/vue.runtime-with-vapor.esm-browser.js' }],
    server: { deps: { inline: [/vue/] } },
  },
})
