import { Button, Card, ListGroup } from 'react-bootstrap';
import Price from './Price.jsx';

export default function Cart({ cart, dispatch }) {
  const total = cart.reduce((sum, l) => sum + l.product.cents * l.quantity, 0);

  return (
    <Card className="shadow-sm">
      <Card.Header as="h2" className="h5 mb-0 py-3">Cart</Card.Header>
      <ListGroup variant="flush" aria-label="Cart items">
        {cart.length === 0 && <ListGroup.Item>Your cart is empty.</ListGroup.Item>}
        {cart.map(({ product, quantity }) => (
          <ListGroup.Item key={product.id} className="d-flex align-items-center">
            <span className="me-auto">{quantity} x {product.name}</span>
            <Button
              size="sm"
              variant="outline-danger"
              onClick={() => dispatch({ type: 'removed', productId: product.id })}
            >
              Remove {product.name}
            </Button>
          </ListGroup.Item>
        ))}
      </ListGroup>
      <Card.Footer className="d-flex align-items-center">
        <strong className="me-auto">Total: <Price cents={total} /></strong>
        <Button
          size="sm"
          variant="outline-secondary"
          disabled={cart.length === 0}
          onClick={() => dispatch({ type: 'emptied' })}
        >
          Empty cart
        </Button>
      </Card.Footer>
    </Card>
  );
}
