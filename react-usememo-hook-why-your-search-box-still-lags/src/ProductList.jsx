import { useCallback, useMemo, useState } from 'react';
import { filterProducts } from './products.js';
import ProductTable from './ProductTable.jsx';
import Toolbar from './Toolbar.jsx';

export default function ProductList({ products }) {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [cart, setCart] = useState([]);

  // Runs only when products, search or category changes.
  const visible = useMemo(
    () => filterProducts(products, { search, category }),
    [products, search, category],
  );

  // Same function on every render, so memo(ProductTable) can skip.
  const handleAdd = useCallback((id) => setCart((items) => [...items, id]), []);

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
