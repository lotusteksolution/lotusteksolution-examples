import { memo, useMemo } from 'react';
import { filterProducts } from './products.js';
import ProductRows from './ProductRows.jsx';

const ProductResults = memo(function ProductResults({ query }) {
  const products = useMemo(() => filterProducts(query), [query]);
  return <ProductRows products={products} />;
});

export default ProductResults;
