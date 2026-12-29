import { useState } from 'react';
import { filterProducts } from './products.js';
import ProductTable from './ProductTable.jsx';
import Toolbar from './Toolbar.jsx';

export default function ProductListBefore({ products }) {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [cart, setCart] = useState([]);

  // Runs on every render, even when only the cart changed.
  const visible = filterProducts(products, { search, category });

  const handleAdd = (id) => setCart((items) => [...items, id]);

  return (
    <section>
      <Toolbar
        search={search}
        onSearch={setSearch}
        category={category}
        onCategory={setCategory}
        cartCount={cart.length}
      />
      <ProductTable products={visible} onAdd={handleAdd} />
    </section>
  );
}
