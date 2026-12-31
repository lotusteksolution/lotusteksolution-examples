import 'server-only'

export type User = { id: string; name: string; role: 'customer' | 'admin' }

export type Order = {
  id: string
  customerId: string
  item: string
  total: number
  status: 'processing' | 'cancelled'
  internalNote: string // for staff only
}

// In-memory stand-in for a real database.
const users: User[] = [
  { id: 'ann', name: 'Ann', role: 'customer' },
  { id: 'bob', name: 'Bob', role: 'customer' },
]

const orders: Order[] = [
  {
    id: 'A-1',
    customerId: 'ann',
    item: 'Mechanical keyboard',
    total: 89,
    status: 'processing',
    internalNote: 'FRAUD-CHECK: card declined twice',
  },
  {
    id: 'A-2',
    customerId: 'ann',
    item: 'USB-C dock',
    total: 129,
    status: 'processing',
    internalNote: 'Supplier price is 61',
  },
  {
    id: 'B-1',
    customerId: 'bob',
    item: 'Laptop stand',
    total: 45,
    status: 'processing',
    internalNote: 'VIP, ship first',
  },
  {
    id: 'B-2',
    customerId: 'bob',
    item: 'Webcam',
    total: 70,
    status: 'processing',
    internalNote: 'Returned one before',
  },
]

export async function findUser(id: string) {
  return users.find((user) => user.id === id)
}

export async function findOrders(customerId: string) {
  return orders.filter((order) => order.customerId === customerId)
}

export async function findOrder(id: string) {
  return orders.find((order) => order.id === id)
}

export async function totalSales() {
  return orders.reduce((sum, order) => sum + order.total, 0)
}

export async function markCancelled(id: string) {
  const order = await findOrder(id)
  if (order) order.status = 'cancelled'
}
