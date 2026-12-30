import { Suspense } from 'react';
import { createRoot } from 'react-dom/client';
import { expect, test, vi } from 'vitest';
import UncachedProfile from './UncachedProfile.jsx';
import { loadUser } from './api.js';

vi.mock('./api.js', () => ({
  loadUser: vi.fn(async (id) => {
    await new Promise((resolve) => setTimeout(resolve, 50));
    return { id, name: 'Ada' };
  }),
}));

// No act() here: this test needs React's real scheduling, as in the browser.
test('a promise created during render keeps fetching', async () => {
  const consoleError = vi.spyOn(console, 'error').mockImplementation(() => {});
  const container = document.createElement('div');
  const root = createRoot(container);

  root.render(
    <Suspense fallback={<p>Loading...</p>}>
      <UncachedProfile id={1} />
    </Suspense>
  );
  await new Promise((resolve) => setTimeout(resolve, 1000));

  console.log('requests in one second:', loadUser.mock.calls.length);
  expect(loadUser.mock.calls.length).toBeGreaterThan(5);
  expect(container.innerHTML).toBe('<p>Loading...</p>');
  expect(consoleError).not.toHaveBeenCalled();

  root.unmount();
  consoleError.mockRestore();
});
