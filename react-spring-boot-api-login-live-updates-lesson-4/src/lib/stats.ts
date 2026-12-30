import type { Order } from '../api/orders'
import { formatMonth } from './format'

export type ChartPoint = { label: string; revenueCents: number }

const isPaid = (order: Order) => order.status === 'paid'

export function getStats(orders: Order[]) {
  const paid = orders.filter(isPaid)
  const refunded = orders.filter((order) => order.status === 'refunded')
  const revenueCents = paid.reduce((sum, order) => sum + order.amountCents, 0)

  return {
    revenueCents,
    orderCount: orders.length,
    averageCents: paid.length === 0 ? 0 : revenueCents / paid.length,
    refundRate: orders.length === 0 ? 0 : refunded.length / orders.length,
  }
}

function revenueBy(orders: Order[], getKey: (order: Order) => string) {
  const totals = new Map<string, number>()
  for (const order of orders.filter(isPaid)) {
    const key = getKey(order)
    totals.set(key, (totals.get(key) ?? 0) + order.amountCents)
  }
  return [...totals]
}

export function revenueByMonth(orders: Order[]): ChartPoint[] {
  return revenueBy(orders, (order) => order.date.slice(0, 7))
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([month, revenueCents]) => ({ label: formatMonth(month), revenueCents }))
}

export function revenueByCategory(orders: Order[]): ChartPoint[] {
  return revenueBy(orders, (order) => order.category)
    .sort(([, a], [, b]) => b - a)
    .map(([label, revenueCents]) => ({ label, revenueCents }))
}
