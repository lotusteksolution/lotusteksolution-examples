import { createServer, type Server } from 'node:http'
import type { AddressInfo } from 'node:net'
import { cacheSignal } from 'react'
import { renderToReadableStream } from 'react-server-dom-webpack/server.edge'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { createApi } from '../api/create-api.ts'

let api: Server
let log: string[]
let errors: ReturnType<typeof vi.spyOn>

beforeEach(async () => {
  log = []
  api = createServer(
    createApi({ reviewDelayMs: 300, log: (line) => log.push(line) }),
  )
  await new Promise<void>((resolve) => api.listen(0, resolve))
  vi.stubEnv('API_URL', `http://localhost:${(api.address() as AddressInfo).port}`)
  vi.resetModules() // empty productStore, fresh API_URL
  errors = vi.spyOn(console, 'error').mockImplementation(() => {})
})

afterEach(() => {
  api.closeAllConnections()
  api.close()
  vi.unstubAllEnvs()
  vi.restoreAllMocks()
})

function render(node: React.ReactNode, signal?: AbortSignal) {
  const stream = renderToReadableStream(node, {}, { signal, onError() {} })
  return new Response(stream).text()
}

const count = (line: string) => log.filter((entry) => entry === line).length

test('cacheSignal() is null outside a render', () => {
  expect(cacheSignal()).toBeNull()
})

test('leaving the page cancels the slow API request, quietly', async () => {
  const { ProductPage } = await import('../src/product-page.tsx')
  const visitor = new AbortController()

  const page = render(<ProductPage id="1" />, visitor.signal).catch(() => {})
  await vi.waitFor(() =>
    expect(log).toContain('started   GET /products/1/reviews'),
  )
  visitor.abort()
  await page

  await vi.waitFor(() =>
    expect(log).toContain('cancelled GET /products/1/reviews'),
  )
  expect(errors).not.toHaveBeenCalled()
})

test('a visitor who stays gets the reviews', async () => {
  const { ProductPage } = await import('../src/product-page.tsx')

  expect(await render(<ProductPage id="1" />)).toContain('Great to type on.')
  expect(log).toContain('finished  GET /products/1/reviews')
})

test('two components share one product request', async () => {
  const { ProductPage } = await import('../src/product-page.tsx')

  await render(<ProductPage id="1" />)
  expect(count('started   GET /products/1')).toBe(1)
})

test('the signal also aborts after a successful render', async () => {
  let signal: AbortSignal | null = null
  let abortedDuringRender: boolean | undefined
  async function Probe() {
    signal = cacheSignal()
    abortedDuringRender = signal?.aborted
    return <p>ok</p>
  }

  expect(await render(<Probe />)).toContain('ok')
  expect(abortedDuringRender).toBe(false)
  expect(signal!.aborted).toBe(true)
})

test('a real API failure is still logged', async () => {
  const { getReviews } = await import('../src/lib/reviews.ts')
  async function Reviews() {
    return <p>{(await getReviews('missing')).length} reviews</p>
  }

  await render(<Reviews />)
  expect(errors).toHaveBeenCalledOnce()
})

test('the store survives renders until the action forgets the product', async () => {
  const { ProductPage } = await import('../src/product-page.tsx')
  const { renameProduct } = await import('../src/action.tsx')

  await render(<ProductPage id="1" />)
  await render(<ProductPage id="1" />)
  expect(count('started   GET /products/1')).toBe(1)

  const form = new FormData()
  form.set('name', 'Quiet keyboard')
  await renameProduct('1', form)

  expect(await render(<ProductPage id="1" />)).toContain('Quiet keyboard')
  expect(count('started   GET /products/1')).toBe(2)
})
