import { useState } from 'react';
import { PRODUCTS } from './api.js';
import ProductRow from './ProductRow.jsx';

export default function CompiledShelf() {
  'use memo';
  const [clicks, setClicks] = useState(0);
  const [lastAdded, setLastAdded] = useState('nothing');

  function handleAdd(product) {
    setLastAdded(product.name);
  }

  return (
    <>
      <button onClick={() => setClicks((c) => c + 1)}>Clicked {clicks}</button>
      <p>Last added: {lastAdded}</p>
      <ProductRow product={PRODUCTS[0]} onAdd={handleAdd} />
    </>
  );
}
