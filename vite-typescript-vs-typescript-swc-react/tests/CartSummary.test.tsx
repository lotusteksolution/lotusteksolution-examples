// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, it } from 'vitest'
import { CartSummary } from '../src/CartSummary.tsx'

afterEach(cleanup)

it('updates the total when the quantity changes', () => {
  render(<CartSummary unitPrice={9.5} />)
  expect(screen.getByText('Total: 9.50')).toBeTruthy()

  fireEvent.click(screen.getByRole('button', { name: 'Add one' }))

  expect(screen.getByText('Total: 19.00')).toBeTruthy()
})
