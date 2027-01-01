import { Alert, Button } from 'react-bootstrap';
import { Link, useLocation } from 'react-router';

export default function NotFoundPage() {
  const location = useLocation();

  return (
    <Alert variant="danger">
      <Alert.Heading>404 — Page Not Found</Alert.Heading>
      <p>
        No route matched <code>{location.pathname}</code>.
      </p>
      <Button as={Link} to="/" variant="outline-danger" size="sm">
        Return to Dashboard
      </Button>
    </Alert>
  );
}
