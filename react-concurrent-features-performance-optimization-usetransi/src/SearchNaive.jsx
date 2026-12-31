import { useState, useTransition } from 'react';
import Form from 'react-bootstrap/Form';
import { PRODUCTS, filterProducts } from './products.js';
import ProductRows from './ProductRows.jsx';

// Looks right, still freezes: do not copy this one.
export default function SearchNaive() {
  const [text, setText] = useState('');
  const [products, setProducts] = useState(PRODUCTS);
  const [isPending, startTransition] = useTransition();

  function handleChange(e) {
    const next = e.target.value;
    setText(next);
    startTransition(() => {
      setProducts(filterProducts(next)); // the filter runs right now, not later
    });
  }

  return (
    <>
      <Form.Control aria-label="Search products" value={text} onChange={handleChange} />
      <div style={{ opacity: isPending ? 0.5 : 1 }}>
        <ProductRows products={products} />
      </div>
    </>
  );
}
