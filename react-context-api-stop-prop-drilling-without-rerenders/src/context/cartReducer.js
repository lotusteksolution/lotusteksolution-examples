export function cartReducer(items, action) {
  switch (action.type) {
    case 'added': {
      const exists = items.some((item) => item.id === action.product.id);

      if (exists) {
        return items.map((item) =>
          item.id === action.product.id
            ? { ...item, quantity: item.quantity + 1 }
            : item
        );
      }
      return [...items, { ...action.product, quantity: 1 }];
    }
    case 'removed':
      return items.filter((item) => item.id !== action.id);
    case 'cleared':
      return [];
    default:
      throw new Error(`Unknown cart action: ${action.type}`);
  }
}

export const countItems = (items) =>
  items.reduce((count, item) => count + item.quantity, 0);

export const totalCents = (items) =>
  items.reduce((sum, item) => sum + item.priceCents * item.quantity, 0);
