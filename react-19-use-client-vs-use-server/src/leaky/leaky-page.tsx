import { findOrders, type User } from '../db.ts'
import { OrderCard } from '../orders/order-card.tsx'
import { cancelAnyOrder } from './actions.ts'
import { SalesReport } from './sales-report.tsx'

export async function LeakyPage({ user }: { user: User }) {
  const orders = await findOrders(user.id)

  return (
    <>
      <h1 className="h3 mb-4">Orders for {user.name} (leaky version)</h1>
      {user.role === 'admin' && <SalesReport />}
      {orders.map((order) => (
        <OrderCard key={order.id} order={order} cancel={cancelAnyOrder} />
      ))}
    </>
  )
}
