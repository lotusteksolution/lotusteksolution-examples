import { StrictMode } from 'react';
import { act, cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import UserProfile from './UserProfile.jsx';
import UserProfileWithHooks from './UserProfileWithHooks.jsx';
import EffectOrder from './EffectOrder.jsx';
import OneBigEffect from './before/OneBigEffect.jsx';
import { LoadThenSave, SaveOnly } from './before/WipedThemes.jsx';

// Every request stays open until the test answers it, so we control who is late.
let requests;

beforeEach(() => {
  localStorage.clear();
  requests = [];
  vi.stubGlobal(
    'fetch',
    vi.fn((url, { signal } = {}) => {
      const request = Promise.withResolvers();
      signal?.addEventListener('abort', () => request.reject(signal.reason));
      requests.push({ url, signal, ...request });
      return request.promise;
    }),
  );
});

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

const answer = (index, name) =>
  act(async () => {
    requests[index].resolve(Response.json({ name, email: `${name}@example.com` }));
  });

describe('the broken versions', () => {
  it('one big effect downloads the user again when only the theme changes', async () => {
    render(<OneBigEffect userId={1} />);
    await userEvent.click(screen.getByRole('button'));
    expect(fetch).toHaveBeenCalledTimes(2);
  });

  it('without an abort, a late answer shows the wrong user', async () => {
    const { rerender } = render(<OneBigEffect userId={1} />);
    rerender(<OneBigEffect userId={2} />);
    await answer(1, 'User two');
    await answer(0, 'User one');
    expect(screen.getByText('User one')).toBeTruthy();
  });

  it('a save effect alone wipes the saved theme on mount', () => {
    localStorage.setItem('app-theme', 'dark');
    render(<SaveOnly />);
    expect(localStorage.getItem('app-theme')).toBe('light');
  });

  it('load + save effects survive without StrictMode', () => {
    localStorage.setItem('app-theme', 'dark');
    render(<LoadThenSave />);
    expect(localStorage.getItem('app-theme')).toBe('dark');
  });

  it('load + save effects wipe the theme under StrictMode', () => {
    localStorage.setItem('app-theme', 'dark');
    render(<LoadThenSave />, { wrapper: StrictMode });
    expect(localStorage.getItem('app-theme')).toBe('light');
  });
});

describe.each([
  ['UserProfile', UserProfile],
  ['UserProfileWithHooks', UserProfileWithHooks],
])('%s', (_name, Profile) => {
  it('does not download the user again when the theme changes', async () => {
    render(<Profile userId={1} />);
    await userEvent.click(screen.getByRole('button', { name: 'Theme: light' }));
    expect(localStorage.getItem('app-theme')).toBe('dark');
    expect(fetch).toHaveBeenCalledTimes(1);
  });

  it('keeps the saved theme, even under StrictMode', () => {
    localStorage.setItem('app-theme', 'dark');
    render(<Profile userId={1} />, { wrapper: StrictMode });
    expect(screen.getByRole('button', { name: 'Theme: dark' })).toBeTruthy();
    expect(localStorage.getItem('app-theme')).toBe('dark');
    expect(document.documentElement.dataset.bsTheme).toBe('dark');
  });

  it('ignores a late answer for the previous user', async () => {
    const { rerender } = render(<Profile userId={1} />);
    rerender(<Profile userId={2} />);
    expect(requests[0].signal.aborted).toBe(true);
    await answer(1, 'User two');
    await answer(0, 'User one');
    expect(screen.getByText('User two')).toBeTruthy();
    expect(screen.queryByText('User one')).toBeNull();
  });

  it('shows an error when the server fails', async () => {
    render(<Profile userId={1} />);
    await act(async () => requests[0].resolve(new Response(null, { status: 500 })));
    expect(screen.getByRole('alert').textContent).toContain('HTTP 500');
  });

  it('follows the window width', () => {
    render(<Profile userId={1} />);
    act(() => {
      window.innerWidth = 500;
      window.dispatchEvent(new Event('resize'));
    });
    expect(screen.getByText('500px, compact')).toBeTruthy();
  });
});

describe('the order of several effects', () => {
  it('runs every cleanup before any new setup, top to bottom', () => {
    const calls = [];
    const log = (entry) => calls.push(entry);

    const { rerender, unmount } = render(<EffectOrder step={1} log={log} />);
    expect(calls.splice(0)).toEqual(['setup A1', 'setup B1']);

    rerender(<EffectOrder step={2} log={log} />);
    expect(calls.splice(0)).toEqual(['cleanup A1', 'cleanup B1', 'setup A2', 'setup B2']);

    unmount();
    expect(calls).toEqual(['cleanup A2', 'cleanup B2']);
  });

  it('StrictMode replays the whole set, not one effect at a time', () => {
    const calls = [];
    const log = (entry) => calls.push(entry);
    render(<EffectOrder step={1} log={log} />, { wrapper: StrictMode });
    expect(calls).toEqual([
      'setup A1', 'setup B1',
      'cleanup A1', 'cleanup B1',
      'setup A1', 'setup B1',
    ]);
  });
});
