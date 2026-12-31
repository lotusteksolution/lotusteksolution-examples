import react from '@vitejs/plugin-react'
import { build, type Rolldown } from 'vite'
import { expect, test } from 'vitest'

test('a Vite app without an RSC plugin ships "use server" code to the browser', async () => {
  const result = (await build({
    configFile: false,
    logLevel: 'silent',
    plugins: [react()],
    build: {
      write: false,
      rollupOptions: { input: 'test/plain-vite/main.tsx' },
    },
  })) as Rolldown.RolldownOutput

  const js = result.output
    .map((file) => (file.type === 'chunk' ? file.code : ''))
    .join('')
  expect(js).toContain('MY-SECRET-KEY')
})
