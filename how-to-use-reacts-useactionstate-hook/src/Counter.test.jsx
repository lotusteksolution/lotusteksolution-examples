import { useActionState } from 'react';
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { saveCount } from './api.js';
import Counter from './Counter.jsx';

vi.mock('./api.js', () => ({ saveCount: vi.fn() }));

beforeEach(() => {
  saveCount.mockReset();
});
afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

test('queues fast clicks and runs them one at a time, in order', async () => {
  const finishers = [];
  saveCount.mockImplementation(() => new Promise((resolve) => finishers.push(resolve)));
  const user = userEvent.setup();
  render(<Counter />);

  await user.click(screen.getByText('Increment'));
  await user.click(screen.getByText('Increment'));
  await user.click(screen.getByText('Increment'));

  // Only the first save has started; the other two wait in the queue.
  expect(saveCount.mock.calls).toEqual([[1]]);
  expect(screen.getByText('Saving...')).toBeTruthy();

  finishers[0]();
  await vi.waitFor(() => expect(saveCount.mock.calls).toEqual([[1], [2]]));
  finishers[1]();
  await vi.waitFor(() => expect(saveCount.mock.calls).toEqual([[1], [2], [3]]));

  // Two saves are done, but React shows the result only when the queue is empty.
  expect(screen.getByText('Count: 0')).toBeTruthy();
  finishers[2]();

  expect(await screen.findByText('Count: 3')).toBeTruthy();
});

test('a failed save keeps the old count and does not cancel the queue', async () => {
  saveCount.mockRejectedValueOnce(new Error('offline')).mockResolvedValue();
  const user = userEvent.setup();
  render(<Counter />);

  await user.click(screen.getByText('Increment'));
  expect(await screen.findByText('Could not save the count.')).toBeTruthy();
  expect(screen.getByText('Count: 0')).toBeTruthy();

  await user.click(screen.getByText('Increment'));
  expect(await screen.findByText('Count: 1')).toBeTruthy();
});

test('calling dispatch outside a transition logs an error and isPending stays false', async () => {
  const consoleError = vi.spyOn(console, 'error').mockImplementation(() => {});
  const pendingValues = [];

  function BrokenCounter() {
    const [count, dispatch, isPending] = useActionState(async (n) => n + 1, 0);
    pendingValues.push(isPending);
    return <button onClick={() => dispatch()}>Clicked {count}</button>;
  }

  const user = userEvent.setup();
  render(<BrokenCounter />);
  await user.click(screen.getByRole('button'));
  expect(await screen.findByText('Clicked 1')).toBeTruthy();

  expect(String(consoleError.mock.calls)).toContain('was called outside of a transition');
  expect(pendingValues).not.toContain(true);
});

test('the made-up (initialState, handlers) signature does not work', () => {
  function OldCounter() {
    const [state] = useActionState({ count: 0 }, { INCREMENT: (s) => ({ count: s.count + 1 }) });
    return <p>Count: {String(state.count)}</p>;
  }

  render(<OldCounter />);
  expect(screen.getByText('Count: undefined')).toBeTruthy();
});
