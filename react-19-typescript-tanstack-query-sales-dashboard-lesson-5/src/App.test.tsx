import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, expect, test, vi } from 'vitest'
import App from './App'
import { testOrders } from './test/orders'

const fetchMock = vi.fn<typeof fetch>()

function renderApp() {
  vi.stubGlobal('fetch', fetchMock)
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  render(
    <QueryClientProvider client={client}>
      <App />
    </QueryClientProvider>,
  )
}

afterEach(() => {
  fetchMock.mockReset()
  vi.unstubAllGlobals()
})

test('shows a loading state, then the dashboard', async () => {
  fetchMock.mockResolvedValue(Response.json(testOrders))
  renderApp()

  expect(screen.getByRole('status')).toBeInTheDocument()
  expect(await screen.findByRole('heading', { name: 'Overview' })).toBeInTheDocument()
  expect(screen.queryByText('Loading orders')).not.toBeInTheDocument()
})

test('shows an error, and recovers when the user tries again', async () => {
  fetchMock.mockResolvedValueOnce(new Response(null, { status: 500 }))
  fetchMock.mockResolvedValueOnce(Response.json(testOrders))
  renderApp()

  expect(await screen.findByRole('alert')).toHaveTextContent('status 500')
  await userEvent.click(screen.getByRole('button', { name: 'Try again' }))

  expect(await screen.findByRole('heading', { name: 'Overview' })).toBeInTheDocument()
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
})
