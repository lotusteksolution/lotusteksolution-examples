import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import Promo from '../../src/before/Promo.jsx'

test('before: the orange override is ignored and the button stays blue', () => {
  render(<Promo />)

  const button = screen.getByRole('button', { name: 'Upgrade plan' })
  expect(getComputedStyle(button).backgroundColor).toBe('rgb(0, 0, 255)')
})
