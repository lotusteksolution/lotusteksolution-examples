import type { Order } from '../api/orders'
import { revenueByCategory, revenueByMonth } from '../lib/stats'
import { Card } from './Card'
import { CategoryChart, MonthChart } from './Charts'
import { OrdersTable } from './OrdersTable'
import { StatCards } from './StatCards'

export function Dashboard({ orders }: { orders: Order[] }) {
  return (
    <>
      <Card id="overview" title="Overview">
        <StatCards orders={orders} />
      </Card>
      <div id="charts" className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <Card title="Revenue by month">
          <MonthChart data={revenueByMonth(orders)} />
        </Card>
        <Card title="Revenue by category">
          <CategoryChart data={revenueByCategory(orders)} />
        </Card>
      </div>
      <Card id="orders" title="Orders">
        <div className="overflow-x-auto">
          <OrdersTable orders={orders} />
        </div>
      </Card>
    </>
  )
}
