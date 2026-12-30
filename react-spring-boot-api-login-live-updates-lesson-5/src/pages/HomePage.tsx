import Badge from 'react-bootstrap/Badge'
import { Link } from 'react-router'
import { Charts } from '../components/Charts'
import { ErrorState, LoadingState } from '../components/QueryStates'
import { StatCards } from '../components/StatCards'
import { useSampleOrders } from '../hooks/useOrders'

export function HomePage() {
  const { data, error, isPending, isFetching, refetch } = useSampleOrders()

  return (
    <div className="vstack gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-2">
        <div>
          <h1 className="h3 fw-bold mb-1">Know how your shop is doing, right now</h1>
          <p className="text-body-secondary mb-0">
            Revenue, orders and refunds in one place. <Badge bg="info">Sample data</Badge>
          </p>
        </div>
        <Link to="/dashboard" className="btn btn-primary">
          Open your dashboard
        </Link>
      </div>
      {isPending && <LoadingState />}
      {error && <ErrorState message={error.message} isRetrying={isFetching} onRetry={() => refetch()} />}
      {data && (
        <>
          <StatCards orders={data} />
          <Charts orders={data} />
        </>
      )}
    </div>
  )
}
