import { useState } from 'react';
import { createProducts } from './products.js';
import ProductListBefore from './ProductListBefore.jsx';
import ProductListBroken from './ProductListBroken.jsx';
import ProductList from './ProductList.jsx';
import ProductListDeferred from './ProductListDeferred.jsx';

// Created once, outside the component, so its reference never changes.
const products = createProducts(5000);

const versions = {
  'No useMemo': ProductListBefore,
  'Broken useMemo': ProductListBroken,
  useMemo: ProductList,
  'useMemo + useDeferredValue': ProductListDeferred,
};

export default function App() {
  const [name, setName] = useState('No useMemo');
  const Version = versions[name];

  return (
    <main>
      <h1>Products</h1>
      <select aria-label="Version" value={name} onChange={(e) => setName(e.target.value)}>
        {Object.keys(versions).map((key) => (
          <option key={key}>{key}</option>
        ))}
      </select>
      <Version products={products} />
    </main>
  );
}
