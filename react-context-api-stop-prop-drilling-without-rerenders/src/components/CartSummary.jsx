import Button from 'react-bootstrap/Button';
import Card from 'react-bootstrap/Card';
import ListGroup from 'react-bootstrap/ListGroup';
import { useAuth } from '../context/AuthContext.jsx';
import { useCartActions, useCartItems } from '../context/CartContext.jsx';
import { totalCents } from '../context/cartReducer.js';
import { formatMoney } from '../products.js';

export function CartSummary() {
  const items = useCartItems();
  const { removeItem, clearCart } = useCartActions();
  const { user } = useAuth();

  return (
    <Card className="shadow-sm">
      <Card.Header as="h2" className="h6 mb-0">
        {user ? `${user.name}'s cart` : 'Your cart'}
      </Card.Header>
      <ListGroup variant="flush">
        {items.length === 0 && <ListGroup.Item>Cart is empty</ListGroup.Item>}
        {items.map((item) => (
          <ListGroup.Item
            key={item.id}
            className="d-flex justify-content-between align-items-center"
          >
            {item.name} x {item.quantity}
            <Button
              variant="outline-danger"
              size="sm"
              aria-label={`Remove ${item.name}`}
              onClick={() => removeItem(item.id)}
            >
              Remove
            </Button>
          </ListGroup.Item>
        ))}
      </ListGroup>
      <Card.Footer className="d-flex justify-content-between align-items-center">
        <strong>Total: {formatMoney(totalCents(items))}</strong>
        <Button
          variant="link"
          size="sm"
          disabled={items.length === 0}
          onClick={clearCart}
        >
          Clear
        </Button>
      </Card.Footer>
      <Card.Body>
        <Button className="w-100" disabled={!user || items.length === 0}>
          {user ? 'Check out' : 'Log in to check out'}
        </Button>
      </Card.Body>
    </Card>
  );
}
