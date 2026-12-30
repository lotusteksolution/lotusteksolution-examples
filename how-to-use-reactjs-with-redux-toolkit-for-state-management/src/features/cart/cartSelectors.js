import { createSelector } from '@reduxjs/toolkit';
import { selectProducts } from '../products/productsSlice';
import { selectQuantities } from './cartSlice';

// Builds a new array, so it must be memoized.
export const selectCartLines = createSelector(
  [selectProducts, selectQuantities],
  (products, quantities) =>
    products
      .filter((product) => quantities[product.id])
      .map((product) => ({
        ...product,
        quantity: quantities[product.id],
        totalCents: product.priceCents * quantities[product.id],
      })),
);

// Returns a number, so plain arithmetic is fine.
export const selectCartTotalCents = (state) =>
  selectCartLines(state).reduce((sum, line) => sum + line.totalCents, 0);
