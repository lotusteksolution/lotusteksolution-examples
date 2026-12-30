export type Order = {
  id: string
  date: string
  customer: string
  product: string
  category: string
  amountCents: number
  status: 'paid' | 'pending' | 'refunded'
}

async function getOrders(url: string, signal?: AbortSignal): Promise<Order[]> {
  const response = await fetch(url, { signal })
  if (!response.ok) {
    throw new Error(`The server answered with status ${response.status}`)
  }
  return response.json()
}

export const fetchSampleOrders = (signal?: AbortSignal) => getOrders('/sample/orders.json', signal)

export const fetchOrders = (signal?: AbortSignal) => getOrders('/sample/orders.json', signal)
