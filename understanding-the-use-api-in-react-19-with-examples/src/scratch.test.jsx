// Small checks of the common mistakes described in the post.
import { Suspense, createContext, use, useEffect, useState } from 'react';
import { act, cleanup, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';

beforeEach(() => {
  vi.spyOn(console, 'error').mockImplementation(() => {});
});

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

test('a promise put into context by an effect crashes the first render', () => {
  const UserContext = createContext(null);

  function LateProvider({ children }) {
    const [promise, setPromise] = useState(null);
    useEffect(() => setPromise(Promise.resolve({ name: 'Ada' })), []);
    return <UserContext value={promise}>{children}</UserContext>;
  }
  function Name() {
    return <p>{use(use(UserContext)).name}</p>;
  }

  expect(() => render(<LateProvider><Name /></LateProvider>)).toThrow(
    'An unsupported type was passed to use(): null'
  );
});

test('try/catch around use() catches the suspension, not the error', async () => {
  const pending = new Promise(() => {});

  function Name() {
    try {
      return <p>{use(pending).name}</p>;
    } catch (error) {
      return <p>{error.message}</p>;
    }
  }

  await act(async () => render(<Suspense fallback="Loading"><Name /></Suspense>));

  expect(screen.getByText(/Suspense Exception: This is not a real error!/)).toBeTruthy();
});
