import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import App from '../../src/App.jsx'
import '../../src/styles/index.css' // too late: App already created the layers

test('mistake: global CSS imported after App wipes out the button colours', () => {
  render(<App />)

  const other = screen.getByRole('button', { name: 'Delete old files' })
  expect(getComputedStyle(other).backgroundColor).toBe('rgba(0, 0, 0, 0)')
})
