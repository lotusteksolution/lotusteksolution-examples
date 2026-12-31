import { expect, test } from 'vitest';
import { cartReducer, totalCents } from '../src/context/cartReducer.js';
import { storedTotalReducer } from '../src/examples/storedTotalReducer.js';
import { products } from '../src/products.js';

const keyboard = products[0]; // $89.00
const addTwiceThenRemove = [
  { type: 'added', product: keyboard },
  { type: 'added', product: keyboard },
  { type: 'removed', id: keyboard.id },
];

test('a stored total charges $89 for an empty cart', () => {
  const start = { items: [], totalCents: 0 };
  const state = addTwiceThenRemove.reduce(storedTotalReducer, start);

  expect(state.items).toEqual([]);
  expect(state.totalCents).toBe(8900);
});

test('a calculated total is zero for an empty cart', () => {
  const items = addTwiceThenRemove.reduce(cartReducer, []);

  expect(items).toEqual([]);
  expect(totalCents(items)).toBe(0);
});

test('an unknown action fails loudly', () => {
  expect(() => cartReducer([], { type: 'ADDED' })).toThrow(
    'Unknown cart action: ADDED'
  );
});
