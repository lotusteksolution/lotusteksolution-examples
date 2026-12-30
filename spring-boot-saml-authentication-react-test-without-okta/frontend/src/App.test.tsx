import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, test, vi } from 'vitest';
import App from './App';

const ana = { username: 'ana@example.com', displayName: 'Ana Ruiz', roles: ['ROLE_PAYROLL', 'ROLE_USER'] };
const ben = { username: 'ben@example.com', displayName: 'Ben Okoro', roles: ['ROLE_USER'] };

function mockBackend(routes: Record<string, () => Response>) {
  const mock = vi.fn(async (url: string, _init?: RequestInit) => routes[url]());
  vi.stubGlobal('fetch', mock);
  return mock;
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
  window.history.replaceState(null, '', '/');
});

test('a 401 shows a real link to the SAML login', async () => {
  mockBackend({ '/api/me': () => new Response(null, { status: 401 }) });
  render(<App />);

  const link = await screen.findByText('Sign in with company account');
  expect(link.tagName).toBe('A');
  expect(link.getAttribute('href')).toBe('/saml2/authenticate/company');
});

test('a failed SAML login is explained', async () => {
  window.history.replaceState(null, '', '/?error=saml');
  mockBackend({ '/api/me': () => new Response(null, { status: 401 }) });
  render(<App />);

  expect(await screen.findByText('Sign-in failed. Please try again.')).toBeTruthy();
});

test('payroll is loaded only for people with the role', async () => {
  const mock = mockBackend({ '/api/me': () => Response.json(ben) });
  render(<App />);

  await screen.findByText('Hello, Ben Okoro');
  expect(mock).toHaveBeenCalledTimes(1);
});

test('sign out sends the CSRF token', async () => {
  document.cookie = 'XSRF-TOKEN=token-123';
  const mock = mockBackend({
    '/api/me': () => Response.json(ana),
    '/api/payroll': () => Response.json([{ month: 'November', status: 'Paid' }]),
    '/logout': () => new Response(null, { status: 204 }),
  });
  render(<App />);
  await screen.findByText('November');

  fireEvent.click(screen.getByText('Sign out'));

  await screen.findByText('Sign in with company account');
  expect(mock).toHaveBeenLastCalledWith('/logout', {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': 'token-123' },
  });
});
