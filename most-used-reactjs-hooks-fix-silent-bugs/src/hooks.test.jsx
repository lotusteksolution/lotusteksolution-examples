import { act, render, renderHook, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { PRODUCTS, searchProducts } from './api.js';
import App from './App.jsx';
import LocaleAboveProvider from './broken/LocaleAboveProvider.jsx';
import MutatingCart from './broken/MutatingCart.jsx';
import PackButton from './broken/PackButton.jsx';
import PlainShelf from './broken/PlainShelf.jsx';
import { useRacySearch } from './broken/useRacySearch.js';
import { cartReducer } from './cartReducer.js';
import CompiledShelf from './CompiledShelf.jsx';
import Price from './Price.jsx';
import { sortProducts } from './sortProducts.js';
import { useProductSearch } from './useProductSearch.js';

// Keep the real code, but let the tests count calls.
vi.mock('./Price.jsx', { spy: true });
vi.mock('./sortProducts.js', { spy: true });
vi.mock('./api.js', { spy: true });

const [monitor, mouse, microphone] = PRODUCTS;
const rendersOf = (product) =>
  Price.mock.calls.filter(([props]) => props.cents === product.cents).length;

beforeEach(() => {
  vi.clearAllMocks();
  searchProducts.mockImplementation(async () => PRODUCTS);
});

async function openShop() {
  const user = userEvent.setup();
  render(<App />);
  await screen.findByText('5 found');
  return user;
}

describe('useState', () => {
  it('broken: +3 adds only 1', async () => {
    const user = userEvent.setup();
    render(<PackButton />);
    await user.click(screen.getByRole('button'));
    expect(screen.getByRole('button').textContent).toBe('+3 (now 2)');
  });

  it('fixed: +3 adds 3', async () => {
    const user = await openShop();
    await user.click(screen.getAllByRole('button', { name: '+3' })[0]);
    expect(screen.getByLabelText('Desk lamp quantity').textContent).toBe('4');
  });
});

describe('useEffect', () => {
  // Types "m" then "mo", and lets the answer for "mo" arrive first.
  async function answerInWrongOrder(useSearch) {
    const answers = {};
    searchProducts.mockImplementation(
      (query) => new Promise((resolve) => (answers[query] = resolve))
    );
    const hook = renderHook(({ query }) => useSearch(query), {
      initialProps: { query: 'm' },
    });
    hook.rerender({ query: 'mo' });
    await act(async () => answers.mo([monitor, mouse]));
    await act(async () => answers.m([monitor, mouse, microphone]));
    return hook.result.current;
  }

  it('broken: the late answer for "m" replaces the results for "mo"', async () => {
    const { items } = await answerInWrongOrder(useRacySearch);
    expect(items).toContain(microphone);
  });

  it('fixed: the late answer is ignored', async () => {
    const { items, isLoading } = await answerInWrongOrder(useProductSearch);
    expect(items).toEqual([monitor, mouse]);
    expect(isLoading).toBe(false);
  });

  it('shows a message when the search fails', async () => {
    searchProducts.mockRejectedValue(new Error('offline'));
    render(<App />);
    expect((await screen.findByRole('alert')).textContent).toContain('Search failed');
  });
});

describe('useContext', () => {
  it('broken: a component cannot read the provider it returns', () => {
    render(<LocaleAboveProvider />);
    expect(screen.getByText('Parent sees en-US')).toBeTruthy();
    expect(screen.getByText(/29,00/)).toBeTruthy();
  });

  it('updates every price when the locale changes', async () => {
    const user = await openShop();
    expect(screen.getByText('$249.00')).toBeTruthy();
    await user.selectOptions(screen.getByLabelText('Price format'), 'de-DE');
    expect(screen.getByText(/249,00/)).toBeTruthy();
  });
});

describe('useRef', () => {
  it('puts the cursor back in the search box after Clear', async () => {
    const user = await openShop();
    await user.click(screen.getByRole('button', { name: 'Clear' }));
    expect(document.activeElement).toBe(screen.getByLabelText('Search products'));
  });
});

describe('useReducer', () => {
  it('broken: a mutated cart never reaches the screen', async () => {
    const user = userEvent.setup();
    render(<MutatingCart />);
    await user.click(screen.getByRole('button'));
    expect(screen.getByRole('button').textContent).toBe('Cart has 0');
  });

  it('fixed: merges quantities without touching the old cart', () => {
    const before = [{ product: mouse, quantity: 1 }];
    const after = cartReducer(before, { type: 'added', product: mouse, quantity: 2 });
    expect(after).toEqual([{ product: mouse, quantity: 3 }]);
    expect(before).toEqual([{ product: mouse, quantity: 1 }]);
  });

  it('adds, totals and removes in the real app', async () => {
    const user = await openShop();
    await user.click(screen.getByRole('button', { name: 'Add Mouse' }));
    await user.click(screen.getByRole('button', { name: 'Add Mouse' }));
    const cart = within(screen.getByLabelText('Cart items'));
    expect(cart.getByText('2 x Mouse')).toBeTruthy();
    expect(screen.getByText('$58.00')).toBeTruthy();
    await user.click(screen.getByRole('button', { name: 'Remove Mouse' }));
    expect(cart.getByText('Your cart is empty.')).toBeTruthy();
  });
});

describe('useMemo', () => {
  it('sorts again for a new sort order, not for a cart change', async () => {
    const user = await openShop();
    sortProducts.mockClear();
    await user.selectOptions(screen.getByLabelText('Price format'), 'de-DE');
    await user.click(screen.getByRole('button', { name: 'Add Mouse' }));
    expect(sortProducts).toHaveBeenCalledTimes(0);
    await user.selectOptions(screen.getByLabelText('Sort by'), 'price');
    expect(sortProducts).toHaveBeenCalledTimes(1);
  });
});

describe('useCallback', () => {
  async function rendersAfterThreeClicks(Shelf) {
    const user = userEvent.setup();
    render(<Shelf />);
    Price.mockClear();
    const button = screen.getByRole('button', { name: /Clicked/ });
    for (let i = 0; i < 3; i++) await user.click(button);
    expect(button.textContent).toBe('Clicked 3');
    return rendersOf(monitor);
  }

  it('broken: memo() alone still re-renders the row every time', async () => {
    expect(await rendersAfterThreeClicks(PlainShelf)).toBe(3);
  });

  it('fixed: with useCallback, adding a mouse re-renders no monitor row', async () => {
    const user = await openShop();
    Price.mockClear();
    await user.click(screen.getByRole('button', { name: 'Add Mouse' }));
    expect(screen.getByText('1 x Mouse')).toBeTruthy();
    expect(rendersOf(monitor)).toBe(0);
  });

  it('React Compiler: the same plain code re-renders 0 times', async () => {
    expect(await rendersAfterThreeClicks(CompiledShelf)).toBe(0);
  });
});
