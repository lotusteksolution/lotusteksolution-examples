import { findOrders, type User } from '../db.ts'
import { cancelOrder } from './actions.ts'
import { OrderCard } from './order-card.tsx'
import { SalesReport } from './sales-report.tsx'

export async function OrdersPage({ user }: { user: User }) {
  const orders = await findOrders(user.id)

  return (
    <>
      <h1 className="h3 mb-4">Orders for {user.name}</h1>
      {user.role === 'admin' && <SalesReport />}
      {orders.map(({ id, item, total, status }) => (
        <OrderCard
          key={id}
          order={{ id, item, total, status }}
          cancel={cancelOrder}
        />
      ))}
    </>
  )
}
