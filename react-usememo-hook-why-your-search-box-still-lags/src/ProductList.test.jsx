import { StrictMode } from 'react';
import { afterEach, beforeEach, expect, inject, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { createProducts, filterProducts, formatPrice } from './products.js';
import ProductListBefore from './ProductListBefore.jsx';
import ProductListBroken from './ProductListBroken.jsx';
import ProductList from './ProductList.jsx';
import ProductListDeferred from './ProductListDeferred.jsx';

// Keep the real functions, but count their calls.
vi.mock('./products.js', { spy: true });

const compiler = inject('compiler'); // true in the "compiler" project
const products = createProducts(30);

const addToCart = () => fireEvent.click(screen.getAllByText('Add')[0]);
const type = (text) =>
  fireEvent.change(screen.getByLabelText('Search'), { target: { value: text } });

beforeEach(() => vi.clearAllMocks());
afterEach(cleanup);

// [component, filter runs after a cart click, the same with React Compiler]
test.each([
  ['ProductListBefore', ProductListBefore, 1, 0],
  ['ProductListBroken', ProductListBroken, 1, 0],
  ['ProductList', ProductList, 0, 0],
  ['ProductListDeferred', ProductListDeferred, 0, 0],
])('%s: filter runs after a cart click', (_, List, plainRuns, compilerRuns) => {
  render(<List products={products} />);
  vi.clearAllMocks();

  addToCart();

  expect(screen.getByText('Cart: 1')).toBeTruthy();
  const runs = compiler ? compilerRuns : plainRuns;
  expect(filterProducts).toHaveBeenCalledTimes(runs);
  // formatPrice runs once per row, so 0 calls means the table was skipped.
  expect(formatPrice).toHaveBeenCalledTimes(runs * products.length);
});

test('useMemo does not skip work while typing: search is a dependency', () => {
  render(<ProductList products={products} />);
  vi.clearAllMocks();

  type('2');
  type('29');

  expect(filterProducts).toHaveBeenCalledTimes(2);
  expect(screen.getAllByRole('listitem')).toHaveLength(1);
});

test('useDeferredValue updates the input first and the list second', () => {
  const { container } = render(<ProductListDeferred products={products} />);
  const section = container.querySelector('section');
  const observer = new MutationObserver(() => {});
  observer.observe(section, { attributeFilter: ['aria-busy'], attributeOldValue: true });
  vi.clearAllMocks();

  type('29');

  // Two commits: false -> true (input updated), then true -> false (list updated).
  expect(observer.takeRecords().map((r) => r.oldValue)).toEqual(['false', 'true']);
  // The first commit reused the cached list, so the filter ran only once.
  expect(filterProducts).toHaveBeenCalledTimes(1);
  expect(screen.getAllByRole('listitem')).toHaveLength(1);
});

test('Strict Mode calls the calculation twice in development', () => {
  render(<ProductList products={products} />, { wrapper: StrictMode });

  // React Compiler swaps useMemo for its own cache, which is not double-called.
  expect(filterProducts).toHaveBeenCalledTimes(compiler ? 1 : 2);
});
