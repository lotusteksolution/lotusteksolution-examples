import { StrictMode } from 'react';
import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import CategoryFetcher from './CategoryFetcher.jsx';
import NaiveCategoryFetcher from './NaiveCategoryFetcher.jsx';
import UserList from './UserList.jsx';
import WindowWidth from './WindowWidth.jsx';

let requests;

// A fake fetch that answers only when the test says so, in any order we like.
beforeEach(() => {
  requests = [];
  vi.stubGlobal('fetch', (url, { signal } = {}) =>
    new Promise((resolve, reject) => {
      signal?.addEventListener('abort', () => reject(signal.reason));
      requests.push({
        url,
        signal,
        reply: (body, status = 200) =>
          act(async () => resolve(new Response(JSON.stringify(body), { status }))),
      });
    }),
  );
});

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
  vi.restoreAllMocks();
});

const requestFor = (name) => requests.find((r) => r.url.includes(`/${name}`));

async function clickUsersThenComments() {
  const user = userEvent.setup();
  await user.click(screen.getByRole('button', { name: /users/i }));
  await user.click(screen.getByRole('button', { name: /comments/i }));
  // The last click is answered first, the older request comes back late.
  await requestFor('comments').reply([{ id: 1, name: 'A comment' }]);
  await requestFor('users').reply([{ id: 1, name: 'Leanne Graham' }]);
}

test('naive version: a slow old response replaces the new one', async () => {
  render(<NaiveCategoryFetcher />);
  await clickUsersThenComments();

  expect(screen.getByRole('heading').textContent).toBe('Data for: comments');
  expect(screen.queryByText('Leanne Graham')).not.toBeNull(); // wrong data
  expect(screen.queryByText('A comment')).toBeNull();
});

test('fixed version: the old request is aborted and ignored', async () => {
  render(<CategoryFetcher />);
  await clickUsersThenComments();

  expect(requestFor('users').signal.aborted).toBe(true);
  expect(screen.queryByText('A comment')).not.toBeNull();
  expect(screen.queryByText('Leanne Graham')).toBeNull();
});

test('naive version: a 404 with an {} body crashes the component', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {});
  render(<NaiveCategoryFetcher />);

  await expect(requestFor('posts').reply({}, 404)).rejects.toThrow('data.slice is not a function');
});

test('fixed version: an HTTP error is shown and can be retried', async () => {
  render(<CategoryFetcher />);
  await requestFor('posts').reply({}, 500);
  expect(screen.getByRole('alert').textContent).toContain('Request failed with status 500');

  fireEvent.click(screen.getByRole('button', { name: 'Try again' }));
  expect(screen.queryByRole('alert')).toBeNull();
  expect(screen.queryByRole('status')).not.toBeNull();

  await requests[1].reply([{ id: 1, title: 'A post' }]);
  expect(screen.queryByText('A post')).not.toBeNull();
});

test('StrictMode sends two requests, aborts the first and keeps the spinner', async () => {
  render(<StrictMode><UserList /></StrictMode>);
  await act(async () => {});

  expect(requests).toHaveLength(2);
  expect(requests.map((r) => r.signal.aborted)).toEqual([true, false]);
  expect(screen.queryByRole('status')).not.toBeNull();

  await requests[1].reply([{ id: 1, name: 'Leanne Graham', email: 'leanne@example.com' }]);
  expect(screen.queryByText(/Leanne Graham/)).not.toBeNull();
  expect(screen.queryByRole('status')).toBeNull();
});

test('unmounting aborts the request', () => {
  const { unmount } = render(<UserList />);
  unmount();
  expect(requests[0].signal.aborted).toBe(true);
});

test('WindowWidth removes its resize listener on unmount', () => {
  const remove = vi.spyOn(window, 'removeEventListener');
  const { unmount } = render(<WindowWidth />);
  unmount();
  expect(remove).toHaveBeenCalledWith('resize', expect.any(Function));
});
