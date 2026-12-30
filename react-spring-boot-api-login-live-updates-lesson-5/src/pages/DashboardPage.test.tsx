import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import { fakeApi } from '../test/fakeApi'
import { testOrders } from '../test/orders'
import { renderApp } from '../test/renderApp'

test('loads the orders from the API and asks again for another period', async () => {
  fakeApi({
    '/api/me': () => Response.json({ name: 'demo' }),
    '/api/orders?days=365': () => Response.json(testOrders),
    '/api/orders?days=30': () => Response.json(testOrders.slice(0, 1)),
  })
  renderApp('/dashboard')

  expect(await screen.findByText('Page 1 of 1 (4 found)')).toBeInTheDocument()
  await userEvent.selectOptions(screen.getByLabelText('Period'), 'Last 30 days')
  expect(await screen.findByText('Page 1 of 1 (1 found)')).toBeInTheDocument()
})

test('shows an error, and recovers when the user tries again', async () => {
  let isDown = true
  fakeApi({
    '/api/me': () => Response.json({ name: 'demo' }),
    '/api/orders?days=365': () => (isDown ? new Response(null, { status: 500 }) : Response.json(testOrders)),
  })
  renderApp('/dashboard')

  expect(await screen.findByRole('alert')).toHaveTextContent('status 500')
  isDown = false
  await userEvent.click(screen.getByRole('button', { name: 'Try again' }))
  expect(await screen.findByText('Page 1 of 1 (4 found)')).toBeInTheDocument()
})
