import { Navigate, Outlet, useLocation } from 'react-router'
import { useUser } from '../hooks/useUser'
import { ErrorState, LoadingState } from './QueryStates'

export function RequireAuth() {
  const { data: user, error, isPending, isFetching, refetch } = useUser()
  const location = useLocation()

  if (isPending) return <LoadingState />
  if (user) return <Outlet />
  if (error) {
    return <ErrorState message={error.message} isRetrying={isFetching} onRetry={() => refetch()} />
  }
  return <Navigate to="/login" replace state={{ from: location.pathname }} />
}
