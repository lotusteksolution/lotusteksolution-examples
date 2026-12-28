import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test } from 'vitest'
import App from '../src/App.jsx'
import Button from '../src/components/Button.jsx'

test('buttons update the counter and reset it', async () => {
  const user = userEvent.setup()
  render(<App />)

  const reset = screen.getByRole('button', { name: 'Reset' })
  expect(reset).toBeDisabled()

  await user.click(screen.getByRole('button', { name: 'Get started' }))
  expect(screen.getByText('You clicked 1 times.')).toBeInTheDocument()

  await user.click(reset)
  expect(screen.getByText('You clicked 0 times.')).toBeInTheDocument()
})

test('the variant prop picks a full set of classes', () => {
  render(<Button variant="danger">Delete</Button>)
  expect(screen.getByRole('button', { name: 'Delete' })).toHaveClass('bg-red-600', 'text-white')
})

test('the menu button opens the mobile menu', async () => {
  const user = userEvent.setup()
  render(<App />)

  const menu = screen.getByRole('button', { name: 'Menu' })
  expect(menu).toHaveAttribute('aria-expanded', 'false')

  await user.click(menu)
  expect(menu).toHaveAttribute('aria-expanded', 'true')
  expect(document.getElementById('main-menu')).toHaveClass('flex')
})
