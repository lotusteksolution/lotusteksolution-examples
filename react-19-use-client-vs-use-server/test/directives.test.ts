import { createHash } from 'node:crypto'
import { readFileSync, readdirSync } from 'node:fs'
import { join } from 'node:path'
import { pathToFileURL } from 'node:url'
import { beforeAll, describe, expect, test, vi } from 'vitest'

const site = 'http://localhost'
let app: { fetch(request: Request): Promise<Response> }

beforeAll(async () => {
  const entry = pathToFileURL(join(process.cwd(), 'dist/rsc/index.js')).href
  app = (await import(/* @vite-ignore */ entry)).default
})

async function signIn(user: string) {
  const response = await app.fetch(
    new Request(`${site}/demo-login?user=${user}`),
  )
  return response.headers.get('set-cookie')!.split(';')[0]
}

async function getPage(path: string, cookie = '') {
  const request = new Request(site + path, { headers: { cookie } })
  return (await app.fetch(request)).text()
}

// What an attacker does: no page, no button, just a POST.
// The build names each server function "<hash of the file path>#<export>".
async function callDirectly(
  file: string,
  name: string,
  args: unknown[],
  cookie = '',
) {
  const hash = createHash('sha256').update(file).digest('hex').slice(0, 12)
  const response = await app.fetch(
    new Request(site, {
      method: 'POST',
      headers: { 'x-rsc-action': `${hash}#${name}`, cookie },
      body: JSON.stringify(args),
    }),
  )
  return { status: response.status, text: await response.text() }
}

function browserFiles() {
  const dir = 'dist/client/assets'
  return readdirSync(dir)
    .filter((file) => file.endsWith('.js'))
    .map((file) => readFileSync(join(dir, file), 'utf8'))
    .join('\n')
}

describe('where the code runs', () => {
  test('a client component is also rendered to HTML on the server', async () => {
    const html = await getPage('/', await signIn('ann'))
    expect(html).toContain('Show details</button>')
  })

  test('only the client component is in the browser bundle', () => {
    const js = browserFiles()
    expect(js).toContain('Show details')
    expect(js).not.toContain('Order not found.') // actions.ts
    expect(js).not.toContain('Orders for') // orders-page.tsx
  })
})

describe('leak 1: props of a client component', () => {
  test('the leaky page sends the internal note to the browser', async () => {
    const html = await getPage('/leaky', await signIn('ann'))
    expect(html).toContain('FRAUD-CHECK')
  })

  test('the safe page does not', async () => {
    const html = await getPage('/', await signIn('ann'))
    expect(html).toContain('Mechanical keyboard')
    expect(html).not.toContain('FRAUD-CHECK')
  })
})

describe('leak 2: "use server" on a component', () => {
  test('a visitor who is not signed in can call the component', async () => {
    const page = await getPage('/leaky')
    expect(page).not.toContain('Total sales')

    const { status, text } = await callDirectly(
      'src/leaky/sales-report.tsx',
      'SalesReport',
      [],
    )
    expect(status).toBe(200)
    expect(text).toContain('Total sales')
    expect(text).toContain('333')
  })

  test('without the directive there is nothing to call', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => {})
    const { status, text } = await callDirectly(
      'src/orders/sales-report.tsx',
      'SalesReport',
      [],
    )
    expect(status).toBe(500)
    expect(text).not.toContain('Total sales')
  })
})

describe('leak 3: a server function without an owner check', () => {
  test('the leaky function lets Ann cancel an order of Bob', async () => {
    const ann = await signIn('ann')
    await callDirectly('src/leaky/actions.ts', 'cancelAnyOrder', ['B-1'], ann)
    expect(await getPage('/', await signIn('bob'))).toContain('cancelled')
  })

  test('the safe function refuses strangers and other customers', async () => {
    const call = (args: unknown[], cookie?: string) =>
      callDirectly('src/orders/actions.ts', 'cancelOrder', args, cookie)
    const ann = await signIn('ann')

    expect((await call(['A-1'])).text).toContain('Please sign in first.')
    expect((await call(['B-2'], ann)).text).toContain('Order not found.')
    expect((await call([{ id: 'A-1' }], ann)).text).toContain(
      'Order not found.',
    )
  })

  test('the owner can cancel, and the new page comes back at once', async () => {
    const ann = await signIn('ann')
    const { text } = await callDirectly(
      'src/orders/actions.ts',
      'cancelOrder',
      ['A-1'],
      ann,
    )
    expect(text).toContain('"error":null')
    expect(text).toContain('"status":"cancelled"')
  })
})
