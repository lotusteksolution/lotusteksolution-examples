import { Dashboard } from './components/Dashboard'
import { Layout } from './components/Layout'
import { ErrorState, LoadingState } from './components/QueryStates'
import { useOrders } from './hooks/useOrders'

export default function App() {
  const { data, error, isPending, isFetching, refetch } = useOrders()

  return (
    <Layout>
      {isPending && <LoadingState />}
      {error && (
        <ErrorState message={error.message} isRetrying={isFetching} onRetry={() => refetch()} />
      )}
      {data && <Dashboard orders={data} />}
    </Layout>
  )
}
