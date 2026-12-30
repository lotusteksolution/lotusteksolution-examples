import { Badge, Button, Card } from 'react-bootstrap';
import { useDispatch, useSelector } from 'react-redux';
import { formatPrice } from '../../formatPrice';
import { itemAdded, selectQuantity } from '../cart/cartSlice';

export default function ProductCard({ product }) {
  const dispatch = useDispatch();
  // Subscribe to one number, not to the whole cart.
  const quantity = useSelector((state) => selectQuantity(state, product.id));

  return (
    <Card className="h-100 shadow-sm">
      <Card.Body>
        <Card.Title as="h2" className="h5">
          {product.name} {quantity > 0 && <Badge bg="success">{quantity}</Badge>}
        </Card.Title>
        <Card.Text>{formatPrice(product.priceCents)}</Card.Text>
        <Button
          onClick={() => dispatch(itemAdded(product.id))}
          aria-label={`Add ${product.name}`}
        >
          Add to cart
        </Button>
      </Card.Body>
    </Card>
  );
}
