// How long does the calculation itself take? Median of 50 runs, after a warm-up.
import { createProducts, filterProducts } from '../src/products.js';

for (const count of [100, 1000, 10000, 100000]) {
  const products = createProducts(count);
  const times = [];
  for (let i = 0; i < 70; i++) {
    const start = performance.now();
    filterProducts(products, { search: '1', category: 'All' });
    if (i >= 20) times.push(performance.now() - start);
  }
  times.sort((a, b) => a - b);
  console.log(`${count} products: ${times[25].toFixed(2)} ms`);
}
