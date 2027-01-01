export function cartReducer(cart, action) {
  switch (action.type) {
    case 'added': {
      const { product, quantity } = action;
      const inCart = cart.some((line) => line.product.id === product.id);
      if (!inCart) return [...cart, { product, quantity }];
      return cart.map((line) =>
        line.product.id === product.id
          ? { ...line, quantity: line.quantity + quantity }
          : line
      );
    }
    case 'removed':
      return cart.filter((line) => line.product.id !== action.productId);
    case 'emptied':
      return [];
    default:
      throw new Error(`Unknown cart action: ${action.type}`);
  }
}
