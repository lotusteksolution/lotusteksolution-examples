import { createContext, useMemo, useReducer } from 'react';
import { cartReducer } from './cartReducer.js';
import { useRequiredContext } from './useRequiredContext.js';

const CartItemsContext = createContext(null);
const CartActionsContext = createContext(null);

export function CartProvider({ children, initialItems = [] }) {
  const [items, dispatch] = useReducer(cartReducer, initialItems);

  // dispatch never changes, so this object is created once.
  const actions = useMemo(
    () => ({
      addItem: (product) => dispatch({ type: 'added', product }),
      removeItem: (id) => dispatch({ type: 'removed', id }),
      clearCart: () => dispatch({ type: 'cleared' }),
    }),
    []
  );

  return (
    <CartActionsContext value={actions}>
      <CartItemsContext value={items}>{children}</CartItemsContext>
    </CartActionsContext>
  );
}

export const useCartItems = () =>
  useRequiredContext(CartItemsContext, 'useCartItems', 'CartProvider');

export const useCartActions = () =>
  useRequiredContext(CartActionsContext, 'useCartActions', 'CartProvider');
