import { memo } from 'react';
import { formatPrice } from './products.js';

const ProductTable = memo(function ProductTable({ products, onAdd }) {
  return (
    <ul>
      {products.map((p) => (
        <li key={p.id}>
          {p.name} - {formatPrice(p.price)}{' '}
          <button onClick={() => onAdd(p.id)}>Add</button>
        </li>
      ))}
    </ul>
  );
});

export default ProductTable;
