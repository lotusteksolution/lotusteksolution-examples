export function sortProducts(products, sortBy) {
  return products.toSorted((a, b) =>
    sortBy === 'price' ? a.cents - b.cents : a.name.localeCompare(b.name)
  );
}
