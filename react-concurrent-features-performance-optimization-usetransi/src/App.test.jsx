import { afterEach, expect, test, vi } from 'vitest';
import App from './App.jsx';
import { mount } from './testUtils.jsx';

let view;
afterEach(() => view.unmount());

test('the page lets you switch between the three search versions', async () => {
  view = mount(<App />);
  const { container } = view;
  await vi.waitFor(() => expect(container.querySelectorAll('.nav-link')).toHaveLength(3), { timeout: 10000 });

  for (const label of ['useTransition', 'useDeferredValue', 'Naive transition']) {
    const tab = [...container.querySelectorAll('.nav-link')].find((el) => el.textContent === label);
    tab.click();
    await vi.waitFor(() => expect(tab.classList).toContain('active'), { timeout: 10000 });
    expect(container.querySelector('caption').textContent).toBe('2000 products');
  }
});
