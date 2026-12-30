import { render } from '@testing-library/react';
import { Provider } from 'react-redux';
import { setupStore } from '../app/store';

export function renderWithStore(ui, { preloadedState, ...options } = {}) {
  const store = setupStore(preloadedState);
  const wrapper = ({ children }) => <Provider store={store}>{children}</Provider>;
  return { store, ...render(ui, { wrapper, ...options }) };
}
