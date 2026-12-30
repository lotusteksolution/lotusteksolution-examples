import { act } from '@testing-library/react';
import { Profiler } from 'react';
import { useSelector } from 'react-redux';
import { expect, test, vi } from 'vitest';
import products from '../public/products.json';
import { selectCartLines } from './features/cart/cartSelectors';
import { itemAdded, selectQuantities } from './features/cart/cartSlice';
import ProductCard from './features/products/ProductCard';
import { renderWithStore } from './test/renderWithStore';

const preloadedState = {
  products: { list: products, status: 'succeeded', error: null },
};

// Same data on screen, but it subscribes to the whole quantities object.
function GreedyCard({ product }) {
  const quantities = useSelector(selectQuantities);
  return <p>{quantities[product.id] ?? 0}</p>;
}

function countRerenders(CardComponent) {
  const rendered = [];
  const { store } = renderWithStore(
    products.map((product) => (
      <Profiler
        key={product.id}
        id={product.id}
        onRender={(id) => rendered.push(id)}
      >
        <CardComponent product={product} />
      </Profiler>
    )),
    { preloadedState },
  );

  rendered.length = 0; // ignore the first render
  act(() => store.dispatch(itemAdded('mouse')));
  return rendered;
}

test('a narrow selector re-renders 1 card', () => {
  expect(countRerenders(ProductCard)).toEqual(['mouse']);
});

test('selecting the whole object re-renders all 6 cards', () => {
  expect(countRerenders(GreedyCard)).toHaveLength(6);
});

test('an unmemoized selector triggers the React Redux warning', () => {
  const warn = vi.spyOn(console, 'warn').mockImplementation(() => {});
  const selectInStock = (state) => state.products.list.filter(Boolean);
  function Bad() {
    return <p>{useSelector(selectInStock).length}</p>;
  }

  renderWithStore(<Bad />, { preloadedState });

  expect(warn).toHaveBeenCalledWith(
    expect.stringContaining('returned a different result when called with the same parameters'),
    expect.anything(),
  );
});

test('selectCartLines returns the same array until its inputs change', () => {
  const { store } = renderWithStore(null, { preloadedState });
  store.dispatch(itemAdded('mouse'));

  const first = selectCartLines(store.getState());
  expect(selectCartLines(store.getState())).toBe(first);

  store.dispatch(itemAdded('mouse'));
  expect(selectCartLines(store.getState())).not.toBe(first);
});
