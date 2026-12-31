import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { filterProducts } from './products.js';
import SearchDeferred from './SearchDeferred.jsx';
import SearchNaive from './SearchNaive.jsx';
import SearchTransition from './SearchTransition.jsx';
import { simulateSlowRow } from './slowRow.js';
import { mount, nextTask, type } from './testUtils.jsx';

// Keep the real 0.1 ms of work, but count how many rows were rendered.
vi.mock('./slowRow.js', async (importOriginal) => {
  const original = await importOriginal();
  return { simulateSlowRow: vi.fn(original.simulateSlowRow) };
});

let view;

async function open(Search) {
  view = mount(<Search />);
  await vi.waitFor(() => expect(caption()).toBe('2000 products'), { timeout: 10000 });
  await nextTask();
  simulateSlowRow.mockClear();
  return view.container.querySelector('input');
}

const caption = () => view.container.querySelector('caption')?.textContent;
const rowsRendered = () => simulateSlowRow.mock.calls.length;

beforeEach(() => simulateSlowRow.mockClear());
afterEach(() => view.unmount());

test('naive transition renders all 2000 old rows before the letter appears', async () => {
  const input = await open(SearchNaive);

  type(input, 'r');
  await Promise.resolve();

  expect(input.value).toBe('r');
  expect(caption()).toBe('2000 products'); // still the old list
  expect(rowsRendered()).toBe(2000); // and we paid for all of it
});

test.each([
  ['useTransition', SearchTransition],
  ['useDeferredValue', SearchDeferred],
])('%s shows the letter without rendering a single row', async (_, Search) => {
  const input = await open(Search);

  type(input, 'r');
  await Promise.resolve();

  expect(input.value).toBe('r');
  expect(rowsRendered()).toBe(0);

  const expected = `${filterProducts('r').length} products`;
  await vi.waitFor(() => expect(caption()).toBe(expected), { timeout: 10000 });
});

test.each([
  ['useTransition', SearchTransition],
  ['useDeferredValue', SearchDeferred],
])('%s abandons a half-finished render when you keep typing', async (_, Search) => {
  const input = await open(Search);
  const captions = [];
  const observer = new MutationObserver(() => captions.push(caption()));
  observer.observe(view.container, { childList: true, characterData: true, subtree: true });

  type(input, 'r');
  while (rowsRendered() === 0) await nextTask();
  const partial = rowsRendered();
  type(input, 'ru');

  const first = filterProducts('r').length;
  const last = filterProducts('ru').length;
  await vi.waitFor(() => expect(caption()).toBe(`${last} products`), { timeout: 10000 });
  observer.disconnect();

  expect(partial).toBeLessThan(first); // React stopped part-way
  expect(captions).not.toContain(`${first} products`); // "r" never reached the screen
  console.log(`abandoned "r" after ${partial} of ${first} rows`);
});
