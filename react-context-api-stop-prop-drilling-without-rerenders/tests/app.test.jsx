import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test, vi } from 'vitest';
import App from '../src/App.jsx';
import { AddToCartButton } from '../src/components/AddToCartButton.jsx';
import { AppProviders } from '../src/context/AppProviders.jsx';
import { ComposedPage } from '../src/examples/Composition.jsx';
import { DrilledPage } from '../src/examples/PropDrilling.jsx';
import { products } from '../src/products.js';

function renderWithProviders(ui, providerProps) {
  return render(<AppProviders {...providerProps}>{ui}</AppProviders>);
}

test('adding a product updates the badge and the total', async () => {
  const user = userEvent.setup();
  renderWithProviders(<App />);

  const add = screen.getByRole('button', { name: 'Add USB-C hub to cart' });
  await user.click(add);
  await user.click(add);

  expect(screen.getByText('Cart: 2')).toBeInTheDocument();
  expect(screen.getByText('Total: $59.98')).toBeInTheDocument();

  await user.click(screen.getByRole('button', { name: 'Remove USB-C hub' }));
  expect(screen.getByText('Total: $0.00')).toBeInTheDocument();
});

test('a logged-in user with items can check out', () => {
  renderWithProviders(<App />, {
    initialUser: { name: 'Linh' },
    initialItems: [{ ...products[0], quantity: 1 }],
  });

  expect(screen.getByRole('button', { name: 'Check out' })).toBeEnabled();
});

test('logging in and out changes the cart panel', async () => {
  const user = userEvent.setup();
  renderWithProviders(<App />);

  await user.click(screen.getByRole('button', { name: 'Log in' }));
  expect(screen.getByText("Linh's cart")).toBeInTheDocument();

  await user.click(screen.getByRole('button', { name: 'Log out Linh' }));
  expect(screen.getByText('Your cart')).toBeInTheDocument();
});

test('the theme button switches Bootstrap to dark mode', async () => {
  const user = userEvent.setup();
  renderWithProviders(<App />);

  await user.click(screen.getByRole('button', { name: 'Dark mode' }));
  expect(document.documentElement).toHaveAttribute('data-bs-theme', 'dark');
});

test('a missing provider gives an error that names the fix', () => {
  const silence = vi.spyOn(console, 'error').mockImplementation(() => {});

  expect(() => render(<AddToCartButton product={products[0]} />)).toThrow(
    'useCartActions must be used inside <CartProvider>'
  );
  silence.mockRestore();
});

test('drilled and composed pages render the same result', () => {
  const user = { name: 'Linh' };
  const drilled = render(<DrilledPage user={user} />).container.innerHTML;
  const composed = render(<ComposedPage user={user} />).container.innerHTML;

  expect(composed).toBe(drilled);
});
