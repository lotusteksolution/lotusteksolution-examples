import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { StrictMode } from 'react';
import { expect, test, vi } from 'vitest';
import products from '../public/products.json';
import App from './App';
import { renderWithStore } from './test/renderWithStore';

function stubFetch(...responses) {
  const fetchMock = vi.fn();
  responses.forEach((response) => fetchMock.mockResolvedValueOnce(response));
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

const ok = () => Response.json(products);

test('one click updates the navbar, the card and the total', async () => {
  stubFetch(ok());
  const user = userEvent.setup();
  renderWithStore(<App />);

  const addKeyboard = await screen.findByRole('button', {
    name: 'Add Mechanical keyboard',
  });
  await user.click(addKeyboard);
  await user.click(addKeyboard);
  await user.click(screen.getByRole('button', { name: 'Add Wireless mouse' }));

  expect(screen.getByTestId('cart-count')).toHaveTextContent('3');
  expect(screen.getByText('2 x Mechanical keyboard')).toBeInTheDocument();
  expect(screen.getByTestId('cart-total')).toHaveTextContent('$213.00');

  await user.click(screen.getByRole('button', { name: 'Clear cart' }));
  expect(screen.getByText('Your cart is empty.')).toBeInTheDocument();
});

test('StrictMode runs the effect twice but only one request is sent', async () => {
  const fetchMock = stubFetch(ok(), ok());
  renderWithStore(
    <StrictMode>
      <App />
    </StrictMode>,
  );

  await screen.findByRole('button', { name: 'Add Desk lamp' });
  expect(fetchMock).toHaveBeenCalledTimes(1);
});

test('a failed request shows the error and can be retried', async () => {
  stubFetch(new Response('', { status: 500 }), ok());
  const user = userEvent.setup();
  renderWithStore(<App />);

  expect(
    await screen.findByText('Could not load products (HTTP 500)'),
  ).toBeInTheDocument();
  await user.click(screen.getByRole('button', { name: 'Try again' }));

  expect(
    await screen.findByRole('button', { name: 'Add Desk lamp' }),
  ).toBeInTheDocument();
});
