import { useState, useTransition } from 'react';
import Form from 'react-bootstrap/Form';
import ProductResults from './ProductResults.jsx';

export default function SearchTransition() {
  const [text, setText] = useState('');
  const [query, setQuery] = useState('');
  const [isPending, startTransition] = useTransition();

  function handleChange(e) {
    const next = e.target.value;
    setText(next); // urgent: the letter must appear now
    startTransition(() => {
      setQuery(next); // not urgent: the table may follow later
    });
  }

  return (
    <>
      <Form.Control aria-label="Search products" value={text} onChange={handleChange} />
      <div aria-busy={isPending} style={{ opacity: isPending ? 0.5 : 1 }}>
        <ProductResults query={query} />
      </div>
    </>
  );
}
