import { Button, Card, ListGroup } from 'react-bootstrap';
import { useDispatch, useSelector } from 'react-redux';
import { formatPrice } from '../../formatPrice';
import { selectCartLines, selectCartTotalCents } from './cartSelectors';
import { cartCleared, itemRemoved } from './cartSlice';

export default function CartSummary() {
  const dispatch = useDispatch();
  const lines = useSelector(selectCartLines);
  const totalCents = useSelector(selectCartTotalCents);

  return (
    <Card className="shadow-sm">
      <Card.Header as="h2" className="h5">
        Your cart
      </Card.Header>
      <ListGroup variant="flush">
        {lines.length === 0 && <ListGroup.Item>Your cart is empty.</ListGroup.Item>}
        {lines.map((line) => (
          <ListGroup.Item
            key={line.id}
            className="d-flex justify-content-between align-items-center"
          >
            <span>
              {line.quantity} x {line.name}
            </span>
            <Button
              size="sm"
              variant="outline-danger"
              onClick={() => dispatch(itemRemoved(line.id))}
              aria-label={`Remove one ${line.name}`}
            >
              Remove
            </Button>
          </ListGroup.Item>
        ))}
      </ListGroup>
      <Card.Footer className="d-flex justify-content-between align-items-center">
        <strong data-testid="cart-total">{formatPrice(totalCents)}</strong>
        <Button
          size="sm"
          variant="secondary"
          disabled={lines.length === 0}
          onClick={() => dispatch(cartCleared())}
        >
          Clear cart
        </Button>
      </Card.Footer>
    </Card>
  );
}
