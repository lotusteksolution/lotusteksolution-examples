import { memo, useState } from 'react';
import { Button, ListGroup } from 'react-bootstrap';
import Price from './Price.jsx';

function ProductRow({ product, onAdd }) {
  const [quantity, setQuantity] = useState(1);

  function addOne() {
    setQuantity((q) => q + 1);
  }

  function addThree() {
    addOne();
    addOne();
    addOne();
  }

  return (
    <ListGroup.Item className="d-flex align-items-center gap-2">
      <div className="me-auto">
        <div className="fw-semibold">{product.name}</div>
        <Price cents={product.cents} />
      </div>
      <output aria-label={`${product.name} quantity`}>{quantity}</output>
      <Button size="sm" variant="outline-secondary" onClick={addOne}>+1</Button>
      <Button size="sm" variant="outline-secondary" onClick={addThree}>+3</Button>
      <Button size="sm" onClick={() => onAdd(product, quantity)}>
        Add {product.name}
      </Button>
    </ListGroup.Item>
  );
}

export default memo(ProductRow);
