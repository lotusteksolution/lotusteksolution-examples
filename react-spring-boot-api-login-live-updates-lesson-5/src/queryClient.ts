import { MutationCache, QueryCache, QueryClient } from '@tanstack/react-query'
import { isUnauthorized } from './api/http'

export function createQueryClient() {
  // Any 401 means the session is gone, so forget the user. RequireAuth does the rest.
  const onError = (error: Error) => {
    if (isUnauthorized(error)) {
      client.setQueryData(['user'], null)
    }
  }

  const client: QueryClient = new QueryClient({
    queryCache: new QueryCache({ onError }),
    mutationCache: new MutationCache({ onError }),
    defaultOptions: {
      queries: {
        staleTime: 60_000,
        retry: (failures, error) => !isUnauthorized(error) && failures < 1,
      },
    },
  })
  return client
}
