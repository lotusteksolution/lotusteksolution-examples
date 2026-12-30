import { Charts } from '../components/Charts'
import { OrdersTable } from '../components/OrdersTable'
import { ErrorState, LoadingState } from '../components/QueryStates'
import { StatCards } from '../components/StatCards'
import { useOrders } from '../hooks/useOrders'

export function DashboardPage() {
  const { data, error, isPending, isFetching, refetch } = useOrders()

  return (
    <div className="vstack gap-3">
      <h1 className="h3 fw-bold">Sales dashboard</h1>
      {isPending && <LoadingState />}
      {error && <ErrorState message={error.message} isRetrying={isFetching} onRetry={() => refetch()} />}
      {data && (
        <>
          <StatCards orders={data} />
          <Charts orders={data} />
          <OrdersTable orders={data} />
        </>
      )}
    </div>
  )
}
