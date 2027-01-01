import '../../src/styles/index.css'
import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import App from '../../src/App.jsx'

test('after: the page override wins, other buttons keep their colour', () => {
  render(<App />)

  const upgrade = screen.getByRole('button', { name: 'Upgrade plan' })
  const other = screen.getByRole('button', { name: 'Delete old files' })
  expect(getComputedStyle(upgrade).backgroundColor).toBe('rgb(180, 83, 9)')
  expect(getComputedStyle(other).backgroundColor).toBe('rgb(11, 99, 197)')
})
