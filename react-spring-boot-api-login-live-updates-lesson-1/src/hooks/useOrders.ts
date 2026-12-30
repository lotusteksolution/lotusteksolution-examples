import { useQuery } from '@tanstack/react-query'
import { fetchOrders, fetchSampleOrders } from '../api/orders'

export function useSampleOrders() {
  return useQuery({
    queryKey: ['sample-orders'],
    queryFn: ({ signal }) => fetchSampleOrders(signal),
  })
}

export function useOrders() {
  return useQuery({
    queryKey: ['orders'],
    queryFn: ({ signal }) => fetchOrders(signal),
  })
}
