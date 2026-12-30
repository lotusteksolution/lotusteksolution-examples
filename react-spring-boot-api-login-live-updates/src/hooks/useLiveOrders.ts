import { useQueryClient } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import type { Order } from '../api/orders'

export function useLiveOrders() {
  const queryClient = useQueryClient()
  const [isLive, setIsLive] = useState(false)

  useEffect(() => {
    let source: EventSource
    let timer: ReturnType<typeof setTimeout>

    function connect() {
      source = new EventSource('/api/orders/stream')

      source.onopen = () => {
        setIsLive(true)
        // Load the orders that arrived while we were not connected.
        queryClient.invalidateQueries({ queryKey: ['orders'] })
      }

      source.addEventListener('order', (event) => {
        const order: Order = JSON.parse(event.data)
        queryClient.setQueriesData<Order[]>({ queryKey: ['orders'] }, (orders) =>
          orders && !orders.some(({ id }) => id === order.id) ? [order, ...orders] : orders,
        )
      })

      source.onerror = () => {
        setIsLive(false)
        // After a lost connection the browser reconnects by itself. After an error status it gives up.
        if (source.readyState === EventSource.CLOSED) {
          queryClient.invalidateQueries({ queryKey: ['orders'] })
          timer = setTimeout(connect, 5000)
        }
      }
    }

    connect()
    return () => {
      clearTimeout(timer)
      source.close()
    }
  }, [queryClient])

  return isLive
}
