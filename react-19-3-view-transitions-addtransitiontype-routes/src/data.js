const cache = new Map();

// Fake API call. The promise is cached so use() gets the same one on re-render.
export function fetchProducts(delay = 300) {
  if (!cache.has('products')) {
    cache.set(
      'products',
      new Promise((resolve) => {
        setTimeout(() => {
          resolve([
            { id: 1, name: 'Desk lamp', price: 39 },
            { id: 2, name: 'Notebook', price: 6 },
            { id: 3, name: 'Headphones', price: 89 },
          ]);
        }, delay);
      }),
    );
  }
  return cache.get('products');
}

export function clearProductCache() {
  cache.clear();
}
