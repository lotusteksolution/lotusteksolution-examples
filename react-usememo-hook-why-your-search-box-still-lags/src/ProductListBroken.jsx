import { useCallback, useMemo, useState } from 'react';
import { filterProducts } from './products.js';
import ProductTable from './ProductTable.jsx';
import Toolbar from './Toolbar.jsx';

export default function ProductListBroken({ products }) {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [cart, setCart] = useState([]);

  // Bug: a new object on every render, so the dependency always "changed".
  const filters = { search, category };
  const visible = useMemo(() => filterProducts(products, filters), [products, filters]);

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
