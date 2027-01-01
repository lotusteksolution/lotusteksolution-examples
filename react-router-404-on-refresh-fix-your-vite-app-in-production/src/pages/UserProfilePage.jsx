import { Button, Card } from 'react-bootstrap';
import { Link, useParams } from 'react-router';

export default function UserProfilePage() {
  const { handle } = useParams();

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <h1 className="h4 mb-2">User Profile: {handle}</h1>
        <p className="text-muted">
          URLs containing a dot like <code>/users/{handle}</code> still resolve to the SPA
          because the server only rejects known static extensions and <code>/assets/</code>.
        </p>
        <Button as={Link} to="/" variant="outline-primary" size="sm">
          Back to Dashboard
        </Button>
      </Card.Body>
    </Card>
  );
}
