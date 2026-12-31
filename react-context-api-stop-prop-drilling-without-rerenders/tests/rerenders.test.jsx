import { Profiler } from 'react';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { AddToCartButton } from '../src/components/AddToCartButton.jsx';
import { CartProvider, useCartItems } from '../src/context/CartContext.jsx';
import { countItems } from '../src/context/cartReducer.js';
import {
  OneBigCartButton,
  OneBigCartProvider,
} from '../src/examples/OneBigCart.jsx';
import { products } from '../src/products.js';

// Renders six buttons, clicks one, and returns how many re-rendered.
async function countButtonUpdates(Provider, CartButton, extra = null) {
  const updated = new Set();
  const onRender = (id, phase) => {
    if (phase !== 'mount') updated.add(id);
  };

  render(
    <Provider>
      {extra}
      {products.map((product) => (
        <Profiler key={product.id} id={product.name} onRender={onRender}>
          <CartButton product={product} />
        </Profiler>
      ))}
    </Provider>
  );

  await userEvent.click(
    screen.getByRole('button', { name: 'Add Webcam to cart' })
  );
  return updated.size;
}

test('one big context re-renders all 6 buttons on one click', async () => {
  expect(await countButtonUpdates(OneBigCartProvider, OneBigCartButton)).toBe(6);
});

test('split contexts re-render none of the 6 buttons', async () => {
  function Count() {
    return <output>{countItems(useCartItems())}</output>;
  }

  expect(
    await countButtonUpdates(CartProvider, AddToCartButton, <Count />)
  ).toBe(0);
  // The click really did reach the cart.
  expect(screen.getByRole('status')).toHaveTextContent('1');
});
