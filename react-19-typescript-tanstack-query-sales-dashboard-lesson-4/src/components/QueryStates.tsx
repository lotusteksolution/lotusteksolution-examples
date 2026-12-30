export function LoadingState() {
  return (
    <div role="status" className="space-y-6">
      <span className="sr-only">Loading orders</span>
      <div className="h-32 animate-pulse rounded-xl bg-line" />
      <div className="h-72 animate-pulse rounded-xl bg-line" />
    </div>
  )
}

type ErrorStateProps = {
  message: string
  isRetrying: boolean
  onRetry: () => void
}

export function ErrorState({ message, isRetrying, onRetry }: ErrorStateProps) {
  return (
    <div role="alert" className="rounded-xl border border-red-600 bg-surface p-5">
      <h2 className="font-semibold">We could not load the orders</h2>
      <p className="mt-1 text-muted">{message}</p>
      <button
        type="button"
        onClick={onRetry}
        disabled={isRetrying}
        className="mt-4 rounded-lg border border-line px-4 py-2 font-medium hover:bg-page disabled:opacity-60"
      >
        {isRetrying ? 'Trying again...' : 'Try again'}
      </button>
    </div>
  )
}
