import { Alert, Badge, Button, Card } from 'react-bootstrap';

export default function ProfileCard({ user, error, layout, width, theme, onToggleTheme }) {
  return (
    <Card className="shadow-sm">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <span>User profile</span>
        <Badge bg="secondary">
          {width}px, {layout}
        </Badge>
      </Card.Header>
      <Card.Body>
        {error && <Alert variant="danger">Could not load the user: {error}</Alert>}
        {!error && !user && <p>Loading...</p>}
        {user && (
          <>
            <Card.Title>{user.name}</Card.Title>
            <Card.Text>{user.email}</Card.Text>
          </>
        )}
        <Button variant="outline-secondary" onClick={onToggleTheme}>
          Theme: {theme}
        </Button>
      </Card.Body>
    </Card>
  );
}
