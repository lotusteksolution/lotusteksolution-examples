import Alert from 'react-bootstrap/Alert'
import Button from 'react-bootstrap/Button'
import Spinner from 'react-bootstrap/Spinner'

export function LoadingState() {
  return (
    <div className="d-flex justify-content-center py-5">
      <Spinner role="status" variant="primary">
        <span className="visually-hidden">Loading</span>
      </Spinner>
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
    <Alert variant="danger">
      <Alert.Heading as="h2" className="h5">
        We could not load the data
      </Alert.Heading>
      <p>{message}</p>
      <Button variant="outline-danger" size="sm" onClick={onRetry} disabled={isRetrying}>
        {isRetrying ? 'Trying again...' : 'Try again'}
      </Button>
    </Alert>
  )
}
