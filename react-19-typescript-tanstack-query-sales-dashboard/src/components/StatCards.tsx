import type { Order } from '../api/orders'
import { formatMoney, formatWholeMoney } from '../lib/format'
import { getStats } from '../lib/stats'

export function StatCards({ orders }: { orders: Order[] }) {
  const stats = getStats(orders)
  const cards = [
    { label: 'Revenue', value: formatWholeMoney(stats.revenueCents) },
    { label: 'Orders', value: stats.orderCount.toLocaleString('en-US') },
    { label: 'Average order', value: formatMoney(stats.averageCents) },
    { label: 'Refund rate', value: `${(stats.refundRate * 100).toFixed(1)}%` },
  ]

  return (
    <dl className="grid grid-cols-2 gap-4 lg:grid-cols-4">
      {cards.map((card) => (
        <div key={card.label} className="rounded-lg bg-page p-4">
          <dt className="text-sm text-muted">{card.label}</dt>
          <dd className="mt-1 text-2xl font-bold">{card.value}</dd>
        </div>
      ))}
    </dl>
  )
}
