export type Order = {
  id: string
  date: string
  customer: string
  product: string
  category: string
  amountCents: number
  status: 'paid' | 'pending' | 'refunded'
}

export async function fetchOrders(signal?: AbortSignal): Promise<Order[]> {
  const response = await fetch('/api/orders.json', { signal })
  if (!response.ok) {
    throw new Error(`The server answered with status ${response.status}`)
  }
  return response.json()
}
