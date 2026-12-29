import { useCallback, useDeferredValue, useMemo, useState } from 'react';
import { filterProducts } from './products.js';
import ProductTable from './ProductTable.jsx';
import Toolbar from './Toolbar.jsx';

export default function ProductListDeferred({ products }) {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [cart, setCart] = useState([]);

  // Lags behind `search` while React is busy with the list.
  const deferredSearch = useDeferredValue(search);

  const visible = useMemo(
    () => filterProducts(products, { search: deferredSearch, category }),
    [products, deferredSearch, category],
  );

  const handleAdd = useCallback((id) => setCart((items) => [...items, id]), []);

  return (
    <section aria-busy={search !== deferredSearch}>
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
