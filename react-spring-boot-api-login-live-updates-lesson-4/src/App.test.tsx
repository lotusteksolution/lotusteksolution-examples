import { screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { fakeApi } from './test/fakeApi'
import { testOrders } from './test/orders'
import { renderApp } from './test/renderApp'

test('the home page shows the sample data', async () => {
  fakeApi({ '/sample/orders.json': () => Response.json(testOrders) })
  renderApp('/')

  expect(await screen.findByText('Revenue by month')).toBeInTheDocument()
  expect(screen.getByText('$360')).toBeInTheDocument()
})
