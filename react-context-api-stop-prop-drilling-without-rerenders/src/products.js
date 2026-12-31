export const products = [
  { id: 1, name: 'Mechanical keyboard', priceCents: 8900 },
  { id: 2, name: 'Wireless mouse', priceCents: 3950 },
  { id: 3, name: 'Laptop stand', priceCents: 4500 },
  { id: 4, name: 'USB-C hub', priceCents: 2999 },
  { id: 5, name: 'Desk lamp', priceCents: 3400 },
  { id: 6, name: 'Webcam', priceCents: 5900 },
];

export const formatMoney = (cents) =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(
    cents / 100
  );
