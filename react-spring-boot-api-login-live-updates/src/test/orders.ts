import type { Order } from '../api/orders'

export const testOrders: Order[] = [
  { id: 'ORD-1', date: '2026-01-10', customer: 'Ava Stone', product: 'Monitor', category: 'Computers', amountCents: 20000, status: 'paid' },
  { id: 'ORD-2', date: '2026-01-20', customer: 'Ben Ortiz', product: 'Speaker', category: 'Audio', amountCents: 5000, status: 'paid' },
  { id: 'ORD-3', date: '2026-02-05', customer: 'Chloe Park', product: 'Desk lamp', category: 'Home', amountCents: 9000, status: 'refunded' },
  { id: 'ORD-4', date: '2026-02-14', customer: 'Ava Stone', product: 'Keyboard', category: 'Computers', amountCents: 11000, status: 'paid' },
]
