export const CATEGORIES = ['Electronics', 'Books', 'Clothing'];

export function createProducts(count) {
  return Array.from({ length: count }, (_, i) => ({
    id: i,
    name: `Product ${i}`,
    price: ((i * 7919) % 10000) / 100, // repeatable "random" price
    category: CATEGORIES[i % CATEGORIES.length],
  }));
}

export function filterProducts(products, { search, category }) {
  const term = search.trim().toLowerCase();
  return products
    .filter((p) => category === 'All' || p.category === category)
    .filter((p) => p.name.toLowerCase().includes(term))
    .sort((a, b) => a.price - b.price); // safe: filter() returned a new array
}

export function formatPrice(price) {
  return `$${price.toFixed(2)}`;
}
