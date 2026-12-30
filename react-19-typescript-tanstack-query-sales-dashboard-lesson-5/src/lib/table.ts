import type { Order } from '../api/orders'

export type SortKey = 'date' | 'customer' | 'product' | 'amountCents' | 'status'
export type Sort = { key: SortKey; ascending: boolean }

export function findOrders(orders: Order[], search: string, sort: Sort): Order[] {
  const text = search.trim().toLowerCase()
  const matches = orders.filter((order) =>
    [order.id, order.customer, order.product, order.status].some((value) =>
      value.toLowerCase().includes(text),
    ),
  )
  const direction = sort.ascending ? 1 : -1

  return matches.sort((a, b) => {
    const left = a[sort.key]
    const right = b[sort.key]
    if (typeof left === 'number' && typeof right === 'number') {
      return (left - right) * direction
    }
    return String(left).localeCompare(String(right)) * direction
  })
}

export function getPage<Row>(rows: Row[], page: number, pageSize: number) {
  const pageCount = Math.max(1, Math.ceil(rows.length / pageSize))
  const start = (page - 1) * pageSize
  return { pageCount, pageRows: rows.slice(start, start + pageSize) }
}
