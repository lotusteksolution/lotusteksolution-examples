import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Row from 'react-bootstrap/Row'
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
    <Row xs={2} lg={4} className="g-3">
      {cards.map((card) => (
        <Col key={card.label}>
          <Card body className="h-100">
            <div className="text-body-secondary small">{card.label}</div>
            <div className="stat-value">{card.value}</div>
          </Card>
        </Col>
      ))}
    </Row>
  )
}
