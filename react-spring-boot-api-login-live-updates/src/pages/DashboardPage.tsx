import { useState } from 'react'
import Badge from 'react-bootstrap/Badge'
import Form from 'react-bootstrap/Form'
import { AddSale } from '../components/AddSale'
import { Charts } from '../components/Charts'
import { OrdersTable } from '../components/OrdersTable'
import { ErrorState, LoadingState } from '../components/QueryStates'
import { StatCards } from '../components/StatCards'
import { useLiveOrders } from '../hooks/useLiveOrders'
import { useOrders } from '../hooks/useOrders'

export function DashboardPage() {
  const [days, setDays] = useState(365)
  const { data, error, isPending, isFetching, refetch } = useOrders(days)
  const isLive = useLiveOrders()

  return (
    <div className="vstack gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <h1 className="h3 fw-bold mb-0">Sales dashboard</h1>
        <div className="d-flex align-items-center gap-2">
          <Badge bg={isLive ? 'success' : 'secondary'}>{isLive ? 'Live' : 'Connecting...'}</Badge>
          <Form.Select
            aria-label="Period"
            value={days}
            onChange={(event) => setDays(Number(event.target.value))}
            className="w-auto"
          >
            <option value={30}>Last 30 days</option>
            <option value={90}>Last 90 days</option>
            <option value={365}>Last 12 months</option>
          </Form.Select>
          <AddSale />
        </div>
      </div>
      {isPending && <LoadingState />}
      {error && <ErrorState message={error.message} isRetrying={isFetching} onRetry={() => refetch()} />}
      {data && (
        <>
          <StatCards orders={data} />
          <Charts orders={data} />
          <OrdersTable key={days} orders={data} />
        </>
      )}
    </div>
  )
}
