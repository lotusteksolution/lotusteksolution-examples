import { startTransition, useState } from 'react';
import { afterEach, expect, test, vi } from 'vitest';
import ReviewPanel from './ReviewPanel.jsx';
import { mount, nextTask } from './testUtils.jsx';

let view;
afterEach(() => view?.unmount());

test('startTransition runs its callback immediately', () => {
  const order = [];
  startTransition(() => {
    order.push('callback');
  });
  order.push('after startTransition');

  expect(order).toEqual(['callback', 'after startTransition']);
});

test('two updates in a timeout cause one render', async () => {
  let renders = 0;
  let update;

  function Order() {
    const [status, setStatus] = useState('new');
    const [total, setTotal] = useState(0);
    renders += 1;
    update = () => {
      setStatus('paid');
      setTotal(40);
    };
    return <p>{`${status} ${total}`}</p>;
  }

  view = mount(<Order />);
  await vi.waitFor(() => expect(view.container.textContent).toBe('new 0'));
  renders = 0;

  setTimeout(update, 0);
  await vi.waitFor(() => expect(view.container.textContent).toBe('paid 40'));
  expect(renders).toBe(1);
});

test('a transition keeps the old review instead of flashing the fallback', async () => {
  view = mount(<ReviewPanel />);
  const text = () => view.container.textContent;

  // First load: nothing to keep on screen, so the fallback shows.
  await vi.waitFor(() => expect(text()).toContain('Loading review...'));
  await vi.waitFor(() => expect(text()).toContain('Review for product 1'), { timeout: 5000 });

  const seen = [];
  const observer = new MutationObserver(() => seen.push(text()));
  observer.observe(view.container, { childList: true, characterData: true, subtree: true });
  view.container.querySelector('button').click();
  await nextTask();
  expect(text()).toContain('Review for product 1');

  await vi.waitFor(() => expect(text()).toContain('Review for product 2'), { timeout: 5000 });
  observer.disconnect();
  expect(seen.join()).not.toContain('Loading review...');
});
