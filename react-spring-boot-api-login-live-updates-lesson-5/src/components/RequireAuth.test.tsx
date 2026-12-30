import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import { fakeApi } from '../test/fakeApi'
import { testOrders } from '../test/orders'
import { renderApp } from '../test/renderApp'

test('sends visitors to the login page without asking for orders', async () => {
  const fetchMock = fakeApi({ '/api/me': () => new Response(null, { status: 401 }) })
  renderApp('/dashboard')

  expect(await screen.findByText('Please log in to continue.')).toBeInTheDocument()
  expect(fetchMock.mock.calls.map(([url]) => url)).toEqual(['/api/me'])
})

test('sends the user to the login page when the session has expired', async () => {
  fakeApi({
    '/api/me': () => Response.json({ name: 'demo' }),
    '/api/orders?days=365': () => Response.json(testOrders),
    '/api/orders?days=30': () => new Response(null, { status: 401 }),
  })
  renderApp('/dashboard')
  await userEvent.selectOptions(await screen.findByLabelText('Period'), 'Last 30 days')

  expect(await screen.findByText('Please log in to continue.')).toBeInTheDocument()
  expect(screen.queryByRole('button', { name: 'Log out' })).not.toBeInTheDocument()
})
