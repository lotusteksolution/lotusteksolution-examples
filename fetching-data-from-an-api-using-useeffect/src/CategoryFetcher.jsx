import { useState } from 'react';
import { Alert, Button, ButtonGroup, Card, ListGroup, Spinner } from 'react-bootstrap';
import { useFetch } from './useFetch.js';

const CATEGORIES = ['posts', 'users', 'comments'];

export default function CategoryFetcher() {
  const [category, setCategory] = useState('posts');
  const { data, error, loading, retry } = useFetch(
    `https://jsonplaceholder.typicode.com/${category}?_limit=5`,
  );

  return (
    <Card className="shadow-sm">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <h2 className="h5 mb-0">Data for: {category}</h2>
        <ButtonGroup size="sm">
          {CATEGORIES.map((name) => (
            <Button
              key={name}
              variant={name === category ? 'primary' : 'outline-primary'}
              onClick={() => setCategory(name)}
            >
              {name}
            </Button>
          ))}
        </ButtonGroup>
      </Card.Header>

      {loading && (
        <Card.Body>
          <Spinner size="sm" role="status" aria-label="Loading data" />
        </Card.Body>
      )}
      {error && (
        <Alert variant="danger" className="m-3">
          {error.message}{' '}
          <Button size="sm" variant="danger" onClick={retry}>Try again</Button>
        </Alert>
      )}
      {data && (
        <ListGroup variant="flush">
          {data.map((item) => (
            <ListGroup.Item key={item.id}>{item.title ?? item.name}</ListGroup.Item>
          ))}
        </ListGroup>
      )}
    </Card>
  );
}
