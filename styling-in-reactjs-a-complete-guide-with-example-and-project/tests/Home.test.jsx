import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import Button from '../src/components/Button/Button.jsx'
import buttonStyles from '../src/components/Button/Button.module.css'
import Home from '../src/pages/Home/Home.jsx'

test('Button keeps its own classes and adds the caller\'s className', () => {
  render(<Button variant="secondary" className="extra">Save</Button>)

  const button = screen.getByRole('button', { name: 'Save' })
  expect(button).toHaveClass(buttonStyles.button, buttonStyles.secondary, 'extra')
  expect(button).not.toHaveClass(buttonStyles.primary)
})

test('the progress bar gets its width from a CSS variable', async () => {
  render(<Home />)
  const bar = screen.getByRole('progressbar', { name: 'Storage used' })
  expect(bar.style.getPropertyValue('--progress')).toBe('80%')

  await userEvent.click(screen.getByRole('button', { name: 'Delete old files' }))

  expect(bar.style.getPropertyValue('--progress')).toBe('70%')
})
