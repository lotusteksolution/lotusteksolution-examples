import { screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { fakeApi } from '../test/fakeApi'
import { FakeEventSource } from '../test/fakeEventSource'
import { testOrders } from '../test/orders'
import { renderApp } from '../test/renderApp'

const newOrder = { ...testOrders[0], id: 'ORD-5', customer: 'Nora Quinn', date: '2026-03-01' }

test('a new sale changes the numbers and the table without a reload', async () => {
  fakeApi({
    '/api/me': () => Response.json({ name: 'demo' }),
    '/api/orders?days=365': () => Response.json(testOrders),
  })
  renderApp('/dashboard')
  expect(await screen.findByText('$360')).toBeInTheDocument()

  FakeEventSource.latest.send('order', newOrder)
  FakeEventSource.latest.send('order', newOrder)

  expect(await screen.findByText('Nora Quinn')).toBeInTheDocument()
  expect(screen.getByText('$560')).toBeInTheDocument()
  expect(screen.getByText('Page 1 of 1 (5 found)')).toBeInTheDocument()
})

test('goes to the login page when the stream is refused after the session ends', async () => {
  let isExpired = false
  fakeApi({
    '/api/me': () => Response.json({ name: 'demo' }),
    '/api/orders?days=365': () => (isExpired ? new Response(null, { status: 401 }) : Response.json(testOrders)),
  })
  renderApp('/dashboard')
  await screen.findByText('$360')
  FakeEventSource.latest.open()
  expect(await screen.findByText('Live')).toBeInTheDocument()

  isExpired = true
  FakeEventSource.latest.fail()
  expect(await screen.findByText('Please log in to continue.')).toBeInTheDocument()
})
