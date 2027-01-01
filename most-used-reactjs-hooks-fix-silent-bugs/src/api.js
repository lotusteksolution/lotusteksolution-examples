export const PRODUCTS = [
  { id: 'p1', name: 'Monitor', cents: 24900 },
  { id: 'p2', name: 'Mouse', cents: 2900 },
  { id: 'p3', name: 'Microphone', cents: 8900 },
  { id: 'p4', name: 'Keyboard', cents: 7900 },
  { id: 'p5', name: 'Desk lamp', cents: 3900 },
];

// A stand-in for a real search API. One-letter searches match more rows, so
// they are slower here: answers can arrive in the wrong order.
export function searchProducts(query) {
  const text = query.trim().toLowerCase();
  const matches = PRODUCTS.filter((p) => p.name.toLowerCase().includes(text));
  const delay = text.length === 1 ? 1500 : 300;
  return new Promise((resolve) => setTimeout(() => resolve(matches), delay));
}
