// Builds three tiny apps and prints how much JavaScript each one ships.
import { fileURLToPath } from 'node:url'
import { gzipSync } from 'node:zlib'
import vue from '@vitejs/plugin-vue'
import { build } from 'vite'

const entries = {
  'createApp, VDOM table': `
    import { createApp } from 'vue'
    import Table from '/src/components/PriceTable.vue'
    createApp(Table, { rows: [] }).mount('#app')`,
  'createApp + interop, Vapor table': `
    import { createApp, h, vaporInteropPlugin } from 'vue'
    import Table from '/src/components/PriceTableVapor.vue'
    createApp({ render: () => h(Table, { rows: [] }) }).use(vaporInteropPlugin).mount('#app')`,
  'createVaporApp, Vapor table': `
    import { createVaporApp } from 'vue'
    import Table from '/src/components/PriceTableVapor.vue'
    createVaporApp(Table, { rows: [] }).mount('#app')`,
}

const table = {}
for (const [name, code] of Object.entries(entries)) {
  const result = await build({
    configFile: false,
    root: fileURLToPath(new URL('..', import.meta.url)),
    logLevel: 'error',
    plugins: [
      vue(),
      {
        name: 'virtual-entry',
        resolveId: (id) => (id === 'virtual:entry' ? '\0entry.js' : null),
        load: (id) => (id === '\0entry.js' ? code : null),
      },
    ],
    build: { write: false, rollupOptions: { input: 'virtual:entry' } },
  })
  const js = result.output.filter((o) => o.type === 'chunk').map((o) => o.code).join('')
  table[name] = {
    'minified kB': Number((Buffer.byteLength(js) / 1000).toFixed(1)),
    'gzip kB': Number((gzipSync(js).length / 1000).toFixed(1)),
  }
}
console.table(table)
