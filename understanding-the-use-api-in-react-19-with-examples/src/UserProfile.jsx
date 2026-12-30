import { use } from 'react';
import Card from 'react-bootstrap/Card';
import AdminActions from './AdminActions.jsx';

export default function UserProfile({ userPromise, showActions }) {
  const user = use(userPromise);

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Card.Title as="h2">{user.name}</Card.Title>
        <Card.Text>
          {user.role}, {user.city}
        </Card.Text>
        <Card.Text className="text-secondary">Loaded at {user.loadedAt}</Card.Text>
        <AdminActions visible={showActions} />
      </Card.Body>
    </Card>
  );
}
