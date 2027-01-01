import { useReducer } from 'react';

function mutatingReducer(cart, action) {
  cart.push(action.product);
  return cart;
}

export default function MutatingCart() {
  const [cart, dispatch] = useReducer(mutatingReducer, []);

  return (
    <button onClick={() => dispatch({ product: 'Mouse' })}>
      Cart has {cart.length}
    </button>
  );
}
