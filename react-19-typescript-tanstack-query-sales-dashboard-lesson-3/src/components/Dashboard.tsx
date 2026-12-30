import type { Order } from '../api/orders'
import { Card } from './Card'

export function Dashboard({ orders }: { orders: Order[] }) {
  return (
    <>
      <Card id="overview" title="Overview">
        <p className="text-muted">{orders.length} orders loaded.</p>
      </Card>
      <Card id="charts" title="Charts">
        <p className="text-muted">Charts will go here.</p>
      </Card>
      <Card id="orders" title="Orders">
        <p className="text-muted">The orders table will go here.</p>
      </Card>
    </>
  )
}
