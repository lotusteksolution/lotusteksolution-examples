import { spawnSync } from 'node:child_process'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { build, createServer } from 'vite'

const configs = [
  { name: 'plugin-react (Oxc)', configFile: 'vite.config.ts' },
  { name: 'plugin-react-swc (SWC)', configFile: 'vite.swc.config.ts' },
]

// Ask a real Vite dev server for the JavaScript it would send to the browser.
async function transformInDev(configFile: string, url: string) {
  const server = await createServer({
    configFile,
    logLevel: 'silent',
    appType: 'custom',
    server: { middlewareMode: true },
  })
  try {
    const result = await server.environments.client.transformRequest(url)
    return result!.code
  } finally {
    await server.close()
  }
}

// Run a production build in memory and return the JavaScript it produces.
async function buildForProduction(configFile: string) {
  const result = await build({
    configFile,
    logLevel: 'silent',
    build: { write: false },
  })
  if (!('output' in result)) throw new Error('Expected a single build output')
  return result.output
    .filter((file) => file.type === 'chunk')
    .map((chunk) => chunk.code)
    .join('\n')
}

afterEach(() => {
  vi.unstubAllEnvs()
})

describe.each(configs)('$name in development', ({ configFile }) => {
  it('removes the types and adds Fast Refresh', async () => {
    const code = await transformInDev(configFile, '/src/CartSummary.tsx')

    expect(code).not.toContain('interface CartSummaryProps')
    expect(code).toContain('$RefreshReg$')
  })

  it('does not report type errors', async () => {
    const code = await transformInDev(configFile, '/fixtures/BrokenCart.tsx')

    expect(code).toContain('unitPrice: "9.50"')
  })
})

describe('type checking', () => {
  it('is done by tsc, whichever plugin you use', () => {
    const tsc = spawnSync('npx', ['tsc', '-p', 'tsconfig.fixtures.json'], {
      encoding: 'utf8',
    })

    expect(tsc.status).not.toBe(0)
    expect(tsc.stdout).toContain('TS2322')
  })
})

describe('production build', () => {
  it('is identical when no SWC options are set', async () => {
    vi.stubEnv('NODE_ENV', 'production')

    const withOxc = await buildForProduction('vite.config.ts')
    const withSwc = await buildForProduction('vite.swc.config.ts')

    expect(withOxc).toContain('Add one')
    expect(withSwc).toBe(withOxc)
  })
})
