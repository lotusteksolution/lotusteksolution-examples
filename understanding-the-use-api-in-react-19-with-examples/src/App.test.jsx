import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import App from './App.jsx';
import { loadCurrentUser, loadUser } from './api.js';
import { clearUsers } from './userCache.js';

vi.mock('./api.js', () => ({ loadUser: vi.fn(), loadCurrentUser: vi.fn() }));

// Each loadUser() call waits here until the test settles it.
let requests;

beforeEach(() => {
  requests = [];
  clearUsers();
  loadUser.mockReset().mockImplementation((id) => {
    const request = { id, ...Promise.withResolvers() };
    requests.push(request);
    return request.promise;
  });
  loadCurrentUser.mockReset().mockResolvedValue({ name: 'Ada', isAdmin: true });
});

afterEach(cleanup);

const user = (id, name, city = 'Hanoi') => ({ id, name, role: 'Developer', city, loadedAt: '10:00' });
const settle = (fn) => act(async () => fn());
const click = (name) => act(async () => fireEvent.click(screen.getByRole('button', { name })));
const openApp = () => act(async () => render(<App />));

test('shows the fallback, then the user, with one request', async () => {
  await openApp();
  expect(screen.getByRole('status').textContent).toContain('Loading user');

  await settle(() => requests[0].resolve(user(1, 'Ada')));

  expect(screen.getByRole('heading', { name: 'Ada' })).toBeTruthy();
  expect(loadUser).toHaveBeenCalledTimes(1);
});

test('going back to a loaded user does not fetch again', async () => {
  await openApp();
  await settle(() => requests[0].resolve(user(1, 'Ada')));
  await click('Ben');
  expect(screen.getByRole('status')).toBeTruthy();
  await settle(() => requests[1].resolve(user(2, 'Ben')));

  await click('Ada');

  expect(screen.getByRole('heading', { name: 'Ada' })).toBeTruthy();
  expect(loadUser).toHaveBeenCalledTimes(2);
});

test('a slow old response cannot replace the selected user', async () => {
  await openApp();
  await click('Ben');
  await settle(() => requests[1].resolve(user(2, 'Ben')));
  await settle(() => requests[0].resolve(user(1, 'Ada')));

  expect(screen.getByRole('heading', { name: 'Ben' })).toBeTruthy();
});

test('refresh keeps the old card on screen while the new one loads', async () => {
  await openApp();
  await settle(() => requests[0].resolve(user(1, 'Ada', 'Hanoi')));

  await click('Refresh');
  expect(screen.getByText(/Hanoi/)).toBeTruthy();
  expect(screen.queryByRole('status')).toBeNull();
  expect(screen.getByRole('button', { name: 'Refreshing...' })).toBeTruthy();

  await settle(() => requests[1].resolve(user(1, 'Ada', 'Da Nang')));
  expect(screen.getByText(/Da Nang/)).toBeTruthy();
});

test('Try again sends a new request after a failure', async () => {
  vi.spyOn(console, 'error').mockImplementation(() => {});
  await openApp();
  await settle(() => requests[0].reject(new Error('HTTP 500')));
  expect(screen.getByRole('alert').textContent).toContain('HTTP 500');

  await click('Try again');
  await settle(() => requests[1].resolve(user(1, 'Ada')));

  expect(screen.getByRole('heading', { name: 'Ada' })).toBeTruthy();
  expect(loadUser).toHaveBeenCalledTimes(2);
  console.error.mockRestore();
});

test('context is read only when the admin actions are switched on', async () => {
  await openApp();
  await settle(() => requests[0].resolve(user(1, 'Ada')));
  expect(screen.queryByRole('button', { name: 'Deactivate account' })).toBeNull();

  await act(async () => fireEvent.click(screen.getByLabelText('Admin actions')));

  expect(screen.getByRole('button', { name: 'Deactivate account' })).toBeTruthy();
});
