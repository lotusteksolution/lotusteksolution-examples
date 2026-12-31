import { createRoot } from 'react-dom/client';

// No act() here: act() flushes everything at once and would hide the scheduling we want to see.
export function mount(element) {
  const container = document.createElement('div');
  document.body.append(container);
  const root = createRoot(container);
  root.render(element);
  return {
    container,
    unmount() {
      root.unmount();
      container.remove();
    },
  };
}

export function type(input, value) {
  const { set } = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value');
  set.call(input, value);
  input.dispatchEvent(new Event('input', { bubbles: true }));
}

export const nextTask = () => new Promise((resolve) => setTimeout(resolve, 0));
