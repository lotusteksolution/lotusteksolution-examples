import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import { fakeApi } from '../test/fakeApi'
import { testOrders } from '../test/orders'
import { renderApp } from '../test/renderApp'

async function sendForm(password: string) {
  await userEvent.type(screen.getByLabelText('Username'), 'demo')
  await userEvent.type(screen.getByLabelText('Password'), password)
  await userEvent.click(screen.getByRole('button', { name: 'Log in' }))
}

test('logs in, sends the CSRF token and opens the dashboard', async () => {
  document.cookie = 'XSRF-TOKEN=token-123'
  let isLoggedIn = false
  const fetchMock = fakeApi({
    '/api/me': () => (isLoggedIn ? Response.json({ name: 'demo' }) : new Response(null, { status: 401 })),
    '/api/login': () => {
      isLoggedIn = true
      return new Response(null, { status: 204 })
    },
    '/api/orders?days=365': () => Response.json(testOrders),
  })
  renderApp('/login')
  await sendForm('demo-password')

  expect(await screen.findByText('Page 1 of 1 (4 found)')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Log out' })).toBeInTheDocument()
  const [, init] = fetchMock.mock.calls.find(([url]) => url === '/api/login')!
  expect(new Headers(init?.headers).get('X-XSRF-TOKEN')).toBe('token-123')
})

test('explains a wrong password', async () => {
  fakeApi({
    '/api/me': () => new Response(null, { status: 401 }),
    '/api/login': () => new Response(null, { status: 401 }),
  })
  renderApp('/login')
  await sendForm('wrong')

  expect(await screen.findByRole('alert')).toHaveTextContent('Wrong username or password.')
})
