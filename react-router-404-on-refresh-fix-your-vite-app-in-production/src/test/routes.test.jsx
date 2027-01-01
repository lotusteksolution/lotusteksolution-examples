import { render, screen } from '@testing-library/react';
import { createMemoryRouter, RouterProvider } from 'react-router';
import { describe, expect, it } from 'vitest';
import { routes } from '../routes';

function renderRoute(initialPath) {
  const router = createMemoryRouter(routes, { initialEntries: [initialPath] });
  return render(<RouterProvider router={router} />);
}

describe('React Router deep links', () => {
  it('renders /dashboard directly on refresh', () => {
    renderRoute('/dashboard');
    expect(screen.getByRole('heading', { name: 'Deployment Dashboard' })).toBeInTheDocument();
  });

  it('renders a nested route like /projects/42/settings directly', () => {
    renderRoute('/projects/42/settings');
    expect(screen.getByRole('heading', { name: 'Storefront Web Settings' })).toBeInTheDocument();
    expect(screen.getByDisplayValue('Vercel')).toBeInTheDocument();
  });

  it('renders dotted route parameters like /users/jane.doe', () => {
    renderRoute('/users/jane.doe');
    expect(screen.getByRole('heading', { name: 'User Profile: jane.doe' })).toBeInTheDocument();
  });

  it('renders the client-side 404 page for unknown app routes', () => {
    renderRoute('/legacy/removed-page');
    expect(screen.getByText('404 — Page Not Found')).toBeInTheDocument();
    expect(screen.getByText('/legacy/removed-page')).toBeInTheDocument();
  });
});
