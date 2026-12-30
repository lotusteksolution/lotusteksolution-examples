import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import type { Order } from '../api/orders'
import { OrdersTable } from './OrdersTable'

const orders: Order[] = Array.from({ length: 25 }, (_, i) => ({
  id: `ORD-${i + 1}`,
  date: `2026-03-${String(i + 1).padStart(2, '0')}`,
  customer: `Customer ${i + 1}`,
  product: 'Monitor',
  category: 'Computers',
  amountCents: (i + 1) * 100,
  status: 'paid',
}))

test('shows the newest orders first, ten at a time', async () => {
  render(<OrdersTable orders={orders} />)

  expect(screen.getAllByRole('row')).toHaveLength(11)
  expect(screen.getAllByRole('row')[1]).toHaveTextContent('Mar 25, 2026')

  await userEvent.click(screen.getByRole('button', { name: 'Next' }))
  expect(screen.getByText('Page 2 of 3 (25 found)')).toBeInTheDocument()
})

test('searching from a later page goes back to page 1', async () => {
  render(<OrdersTable orders={orders} />)
  await userEvent.click(screen.getByRole('button', { name: 'Next' }))
  await userEvent.type(screen.getByRole('searchbox'), 'customer 25')

  expect(screen.getByText('Page 1 of 1 (1 found)')).toBeInTheDocument()
  expect(screen.getByRole('cell', { name: 'Customer 25' })).toBeInTheDocument()
})

test('clicking a header sorts, clicking again flips the order', async () => {
  render(<OrdersTable orders={orders} />)
  const amount = screen.getByRole('button', { name: 'Amount' })

  await userEvent.click(amount)
  expect(screen.getAllByRole('row')[1]).toHaveTextContent('$1.00')
  expect(screen.getByRole('columnheader', { name: 'Amount' })).toHaveAttribute('aria-sort', 'ascending')

  await userEvent.click(amount)
  expect(screen.getAllByRole('row')[1]).toHaveTextContent('$25.00')
})
