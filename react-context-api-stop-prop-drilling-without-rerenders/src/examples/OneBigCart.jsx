import { createContext, useContext, useReducer } from 'react';
import { cartReducer } from '../context/cartReducer.js';

// The version most tutorials stop at: state and dispatch in one value.
const CartContext = createContext(null);

export function OneBigCartProvider({ children }) {
  const [items, dispatch] = useReducer(cartReducer, []);

  return (
    <CartContext value={{ items, dispatch }}>{children}</CartContext>
  );
}

export function OneBigCartButton({ product }) {
  const { dispatch } = useContext(CartContext);

  return (
    <button onClick={() => dispatch({ type: 'added', product })}>
      Add {product.name} to cart
    </button>
  );
}
