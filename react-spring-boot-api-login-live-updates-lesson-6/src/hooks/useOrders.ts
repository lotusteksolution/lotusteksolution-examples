import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { fetchOrders, fetchSampleOrders } from '../api/orders'

export function useSampleOrders() {
  return useQuery({
    queryKey: ['sample-orders'],
    queryFn: ({ signal }) => fetchSampleOrders(signal),
  })
}

export function useOrders(days: number) {
  return useQuery({
    queryKey: ['orders', days],
    queryFn: ({ signal }) => fetchOrders(days, signal),
    placeholderData: keepPreviousData,
  })
}
