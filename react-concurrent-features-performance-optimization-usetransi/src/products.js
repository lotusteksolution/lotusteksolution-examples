const STYLES = ['Wireless', 'Compact', 'Foldable', 'Rugged', 'Silent'];
const TYPES = ['Keyboard', 'Monitor', 'Headset', 'Webcam', 'Speaker', 'Charger', 'Lamp', 'Stand'];

// Built once, outside any component, so its identity never changes.
export const PRODUCTS = Array.from({ length: 2000 }, (_, i) => ({
  id: i + 1,
  name: `${STYLES[i % STYLES.length]} ${TYPES[i % TYPES.length]} ${i + 1}`,
  price: 15 + ((i * 7) % 180),
}));

export function filterProducts(query) {
  const needle = query.trim().toLowerCase();
  return PRODUCTS.filter((p) => p.name.toLowerCase().includes(needle));
}
