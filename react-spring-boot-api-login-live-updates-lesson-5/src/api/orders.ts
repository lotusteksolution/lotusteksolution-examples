import { request } from './http'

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
  const response = await request(url, { signal })
  return response.json()
}

export const fetchSampleOrders = (signal?: AbortSignal) => getOrders('/sample/orders.json', signal)

export const fetchOrders = (days: number, signal?: AbortSignal) =>
  getOrders(`/api/orders?days=${days}`, signal)
