import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, describe, expect, it, vi } from 'vitest';
import ProductStorefront from './ProductStorefront.jsx';

const FULL_PAGE = {
  product: {
    id: 'kb-75',
    name: 'Mechanical Keyboard 75%',
    priceCents: 12900,
    description: 'Hot-swappable tactile switches with aluminum frame.',
  },
  inventory: {
    status: 'OK',
    data: { availableCount: 14, inStock: true },
    message: null,
  },
  reviews: {
    status: 'OK',
    data: [
      { id: 'rev-1', author: 'Maya', rating: 5, comment: 'Solid build and quiet stabilizers.' },
    ],
    message: null,
  },
  degraded: false,
};

afterEach(() => {
  vi.restoreAllMocks();
});

describe('ProductStorefront', () => {
  it('loads product, stock, and reviews in one BFF call', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: async () => FULL_PAGE,
    });

    render(<ProductStorefront />);

    expect(await screen.findByText('Mechanical Keyboard 75%')).toBeInTheDocument();
    expect(screen.getByText('14 in stock')).toBeInTheDocument();
    expect(screen.getByText('Solid build and quiet stabilizers.')).toBeInTheDocument();
    expect(fetchMock).toHaveBeenCalledTimes(1);
    expect(fetchMock.mock.calls[0][0]).toBe('/bff/products/kb-75');
  });

  it('keeps checkout working when reviews are degraded', async () => {
    const user = userEvent.setup();
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: async () => ({
        ...FULL_PAGE,
        reviews: {
          status: 'UNAVAILABLE',
          data: [],
          message: 'Customer reviews are temporarily unavailable.',
        },
        degraded: true,
      }),
    });

    render(<ProductStorefront />);

    expect(await screen.findByText('Mechanical Keyboard 75%')).toBeInTheDocument();
    expect(screen.getByText('Customer reviews are temporarily unavailable.')).toBeInTheDocument();
    expect(screen.getByText('Partial data mode')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Add to Cart' }));
    expect(screen.getByText('Cart: 1')).toBeInTheDocument();
  });

  it('isolates a widget crash inside SectionBoundary without blanking the page', async () => {
    const consoleErrorSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: async () => FULL_PAGE,
    });

    function CrashingReviews() {
      throw new Error('Malformed review payload');
    }

    render(<ProductStorefront ReviewsComponent={CrashingReviews} />);

    expect(await screen.findByText('Mechanical Keyboard 75%')).toBeInTheDocument();
    expect(screen.getByText('14 in stock')).toBeInTheDocument();
    expect(
      screen.getByText('Customer reviews could not be displayed right now.')
    ).toBeInTheDocument();
    expect(consoleErrorSpy).toHaveBeenCalled();
  });

  it('aborts stale requests when the user switches products rapidly', async () => {
    const user = userEvent.setup();
    let resolveFirstRequest;

    vi.spyOn(globalThis, 'fetch').mockImplementation((url, { signal }) => {
      if (url.endsWith('/kb-75')) {
        return new Promise((resolve, reject) => {
          signal.addEventListener('abort', () => {
            const abortError = new Error('Aborted');
            abortError.name = 'AbortError';
            reject(abortError);
          });
          resolveFirstRequest = () =>
            resolve({
              ok: true,
              json: async () => FULL_PAGE,
            });
        });
      }

      return Promise.resolve({
        ok: true,
        json: async () => ({
          ...FULL_PAGE,
          product: {
            id: 'mouse-pro',
            name: 'Wireless Mouse Pro',
            priceCents: 7900,
            description: 'Low-latency optical sensor with USB-C charging.',
          },
        }),
      });
    });

    render(<ProductStorefront />);

    // Switch immediately before the first product finishes loading
    await user.click(screen.getByRole('button', { name: 'Wireless Mouse' }));
    expect(await screen.findByText('Wireless Mouse Pro')).toBeInTheDocument();

    // Even if the slow first response resolves later, it must not overwrite the UI
    resolveFirstRequest();
    await waitFor(() => {
      expect(screen.getByText('Wireless Mouse Pro')).toBeInTheDocument();
    });
    expect(screen.queryByText('Mechanical Keyboard 75%')).not.toBeInTheDocument();
  });
});
