import { Alert, Badge, Card, ListGroup } from 'react-bootstrap';

export default function ReviewsPanel({ reviews }) {
  if (!reviews || reviews.status !== 'OK') {
    return (
      <Card className="shadow-sm">
        <Card.Body>
          <Card.Title as="h5">Customer Reviews</Card.Title>
          <Alert variant="info" className="mb-0">
            {reviews?.message || 'Customer reviews are temporarily unavailable.'}
          </Alert>
        </Card.Body>
      </Card>
    );
  }

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Card.Title as="h5" className="mb-3">
          Customer Reviews
        </Card.Title>
        {reviews.data.length === 0 ? (
          <p className="text-muted mb-0">No reviews yet.</p>
        ) : (
          <ListGroup variant="flush">
            {reviews.data.map((review) => (
              <ListGroup.Item key={review.id} className="px-0">
                <div className="d-flex justify-content-between align-items-center mb-1">
                  <strong>{review.author}</strong>
                  <Badge bg="dark">{review.rating} / 5</Badge>
                </div>
                <p className="mb-0 text-secondary">{review.comment}</p>
              </ListGroup.Item>
            ))}
          </ListGroup>
        )}
      </Card.Body>
    </Card>
  );
}
