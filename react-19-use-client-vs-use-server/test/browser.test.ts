import { join } from 'node:path'
import { pathToFileURL } from 'node:url'
import { JSDOM } from 'jsdom'
import { expect, test, vi } from 'vitest'

const site = 'http://localhost'
const load = (file: string) =>
  import(/* @vite-ignore */ pathToFileURL(join(process.cwd(), file)).href)

// The whole round trip: server HTML, hydration, click, POST, new page.
test('clicking "Cancel order" calls the server and updates the page', async () => {
  const app = (await load('dist/rsc/index.js')).default
  const login = await app.fetch(new Request(`${site}/demo-login?user=ann`))
  const cookie = login.headers.get('set-cookie').split(';')[0]
  const page = await app.fetch(new Request(site, { headers: { cookie } }))
  const html: string = await page.text()

  // jsdom cannot run the import() that starts the app, so the test does it.
  const importCall = /import\(\\?"\/(assets\/[^"\\]+)\\?"\)/
  const clientEntry = html.match(importCall)![1]
  const { window } = new JSDOM(html.replace(importCall, ''), {
    url: site,
    runScripts: 'dangerously',
  })
  vi.stubGlobal('window', window)
  vi.stubGlobal('document', window.document)
  const calls: string[] = []
  vi.stubGlobal('fetch', (url: string, init: RequestInit) => {
    const headers = new Headers(init.headers)
    calls.push(`${init.method} ${headers.get('x-rsc-action')}`)
    headers.set('cookie', cookie)
    return app.fetch(new Request(url, { ...init, headers }))
  })

  await load(join('dist/client', clientEntry))

  const card = () => window.document.querySelector('.card')!
  const button = (text: string) =>
    [...card().querySelectorAll('button')].find((b) => b.textContent === text)

  await vi.waitFor(() => {
    button('Show details')?.click()
    expect(card().textContent).toContain('Order A-1, total $89')
  })
  expect(calls).toEqual([]) // local state: no request

  button('Cancel order')!.click()
  await vi.waitFor(() =>
    expect(card().querySelector('.badge')!.textContent).toBe('cancelled'),
  )
  expect(calls).toEqual([expect.stringMatching(/^POST \w+#cancelOrder$/)])
})
