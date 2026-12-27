import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { AfterCatalog, BeforeCatalog } from './Catalog.jsx';
import { createExternalStore } from './externalStore.js';
import { setProductFetcher } from './products.js';
import { createStore } from './transitionStore.js';

let pending;

beforeEach(() => {
  pending = {};
  setProductFetcher((category) => {
    if (category === 'books') return Promise.resolve(['Refactoring']);
    return new Promise((resolve) => {
      pending[category] = resolve;
    });
  });
});

afterEach(cleanup);

async function showBooks(ui) {
  await act(async () => render(ui));
  expect(screen.getByText('Refactoring')).toBeTruthy();
}

describe('switching category while the next list is loading', () => {
  it('useSyncExternalStore hides the current list behind the fallback', async () => {
    await showBooks(<BeforeCatalog store={createExternalStore('books')} />);

    await act(async () => fireEvent.click(screen.getByText('games')));

    // startTransition did not help: the update was synchronous.
    expect(screen.getByText('Loading products...')).toBeTruthy();
    // React keeps the old list in the DOM but hides it.
    expect(screen.getByText('Refactoring').closest('ul').style.display).toBe('none');
  });

  it('the transition store keeps the current list until the next one is ready', async () => {
    await showBooks(<AfterCatalog store={createStore('books')} />);

    await act(async () => fireEvent.click(screen.getByText('games')));

    expect(screen.queryByText('Loading products...')).toBeNull();
    expect(screen.getByText('Refactoring').closest('ul').style.display).toBe('');

    await act(async () => pending.games(['Chess set']));

    expect(screen.getByText('Chess set')).toBeTruthy();
    expect(screen.queryByText('Refactoring')).toBeNull();
  });
});

describe('createStore with a reducer', () => {
  it('runs the reducer synchronously inside update', () => {
    const cart = createStore(0, (count, action) =>
      action.type === 'add' ? count + action.amount : count,
    );
    cart.update({ type: 'add', amount: 10 });
    expect(cart.get()).toBe(10);
  });
});
