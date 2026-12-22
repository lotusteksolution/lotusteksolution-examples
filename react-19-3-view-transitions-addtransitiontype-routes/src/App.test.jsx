import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import App from './App.jsx';
import { clearProductCache } from './data.js';
import { getNavigationType } from './routes.js';

describe('getNavigationType', () => {
  it('returns nav-forward when moving to a later tab', () => {
    expect(getNavigationType('/', '/about')).toBe('nav-forward');
  });

  it('returns nav-back when moving to an earlier tab', () => {
    expect(getNavigationType('/about', '/products')).toBe('nav-back');
  });

  it('returns nav-replace for unknown routes', () => {
    expect(getNavigationType('/', '/missing')).toBe('nav-replace');
  });
});

// jsdom has no View Transition API, so we stand in for the browser and
// record what React asks it to do.
function pageClass() {
  return document.querySelector('main')?.style.viewTransitionClass;
}

function installFakeViewTransitions() {
  const calls = [];
  document.fonts = { status: 'loaded', ready: Promise.resolve() };
  document.startViewTransition = vi.fn((options) => {
    const call = { types: [...(options.types ?? [])] };
    calls.push(call);
    const updateDone = Promise.resolve().then(() => {
      call.oldClass = pageClass(); // old page, before React swaps the DOM
      options.update();
      call.newClass = pageClass(); // new page, after the swap
    });
    return {
      ready: updateDone,
      finished: updateDone,
      updateCallbackDone: updateDone,
      skipTransition() {},
    };
  });
  document.documentElement.getAnimations = () => [];
  Element.prototype.animate = () => ({ cancel() {}, finished: Promise.resolve() });
  return calls;
}

describe('route transitions', () => {
  let calls;

  beforeEach(() => {
    window.history.replaceState(null, '', '/');
    clearProductCache();
    calls = installFakeViewTransitions();
  });

  afterEach(() => {
    cleanup();
    delete document.startViewTransition;
  });

  it('passes the direction to the browser as a transition type', async () => {
    render(<App />);
    expect(screen.getByRole('heading', { name: 'Home' })).toBeTruthy();

    await act(async () => {
      fireEvent.click(screen.getByRole('link', { name: 'About' }));
    });
    expect(await screen.findByRole('heading', { name: 'About' })).toBeTruthy();
    expect(window.location.pathname).toBe('/about');
    expect(calls.at(-1).types).toContain('nav-forward');

    await act(async () => {
      fireEvent.click(screen.getByRole('link', { name: 'Home' }));
    });
    expect(await screen.findByRole('heading', { name: 'Home' })).toBeTruthy();
    expect(calls.at(-1).types).toContain('nav-back');
  });

  it('picks enter and exit classes from the transition type', async () => {
    render(<App />);

    await act(async () => {
      fireEvent.click(screen.getByRole('link', { name: 'About' }));
    });
    await screen.findByRole('heading', { name: 'About' });
    expect(calls.at(-1)).toMatchObject({
      oldClass: 'slide-to-left',
      newClass: 'slide-from-right',
    });

    await act(async () => {
      fireEvent.click(screen.getByRole('link', { name: 'Home' }));
    });
    await screen.findByRole('heading', { name: 'Home' });
    expect(calls.at(-1)).toMatchObject({
      oldClass: 'slide-to-right',
      newClass: 'slide-from-left',
    });
  });

  it('shows the Suspense fallback first, then the loaded list', async () => {
    render(<App />);

    await act(async () => {
      fireEvent.click(screen.getByRole('link', { name: 'Products' }));
    });
    expect(await screen.findByText('Loading products...')).toBeTruthy();
    expect(await screen.findByText(/Headphones/)).toBeTruthy();
    expect(screen.queryByText('Loading products...')).toBeNull();
  });

  it('uses the back button direction on popstate', async () => {
    render(<App />);

    await act(async () => {
      fireEvent.click(screen.getByRole('link', { name: 'About' }));
    });
    await screen.findByRole('heading', { name: 'About' });

    await act(async () => {
      window.history.replaceState(null, '', '/');
      window.dispatchEvent(new PopStateEvent('popstate'));
    });
    expect(await screen.findByRole('heading', { name: 'Home' })).toBeTruthy();
    expect(calls.at(-1).types).toContain('nav-back');
  });
});
