import { useEffect, useState } from 'react';
import { Alert, Card, ListGroup, Spinner } from 'react-bootstrap';
import { fetchJson } from './fetchJson.js';

const USERS_URL = 'https://jsonplaceholder.typicode.com/users';

export default function UserList() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const controller = new AbortController();
    const { signal } = controller;

    async function loadUsers() {
      try {
        const data = await fetchJson(USERS_URL, signal);
        if (!signal.aborted) setUsers(data);
      } catch (err) {
        if (!signal.aborted) setError(err);
      } finally {
        if (!signal.aborted) setLoading(false);
      }
    }

    loadUsers();
    return () => controller.abort();
  }, []);

  return (
    <Card className="shadow-sm">
      <Card.Header as="h2" className="h5">User List</Card.Header>
      {loading && (
        <Card.Body>
          <Spinner size="sm" role="status" aria-label="Loading users" />
        </Card.Body>
      )}
      {error && <Alert variant="danger" className="m-3">{error.message}</Alert>}
      {!loading && !error && (
        <ListGroup variant="flush">
          {users.map((user) => (
            <ListGroup.Item key={user.id}>
              {user.name} <span className="text-secondary">{user.email}</span>
            </ListGroup.Item>
          ))}
        </ListGroup>
      )}
    </Card>
  );
}
