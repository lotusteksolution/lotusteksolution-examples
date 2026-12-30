import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import App from './App'

test('shows the dashboard title and its three sections', () => {
  render(<App />)

  expect(screen.getByRole('heading', { name: 'Sales Dashboard' })).toBeInTheDocument()
  for (const name of ['Overview', 'Charts', 'Orders']) {
    expect(screen.getByRole('heading', { name })).toBeInTheDocument()
  }
})
