import { useDeferredValue, useState } from 'react';
import Form from 'react-bootstrap/Form';
import ProductResults from './ProductResults.jsx';

export default function SearchDeferred() {
  const [text, setText] = useState('');
  const query = useDeferredValue(text);
  const isStale = text !== query;

  return (
    <>
      <Form.Control
        aria-label="Search products"
        value={text}
        onChange={(e) => setText(e.target.value)}
      />
      <div aria-busy={isStale} style={{ opacity: isStale ? 0.5 : 1 }}>
        <ProductResults query={query} />
      </div>
    </>
  );
}
