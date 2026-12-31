import Button from 'react-bootstrap/Button';
import { useCartActions } from '../context/CartContext.jsx';

export function AddToCartButton({ product }) {
  const { addItem } = useCartActions();

  return (
    <Button
      size="sm"
      aria-label={`Add ${product.name} to cart`}
      onClick={() => addItem(product)}
    >
      Add to cart
    </Button>
  );
}
