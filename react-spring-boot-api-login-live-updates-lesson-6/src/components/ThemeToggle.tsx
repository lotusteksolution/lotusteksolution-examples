import { useState } from 'react'
import Button from 'react-bootstrap/Button'

export function ThemeToggle() {
  const [isDark, setIsDark] = useState(document.documentElement.dataset.bsTheme === 'dark')

  function toggle() {
    const theme = isDark ? 'light' : 'dark'
    document.documentElement.dataset.bsTheme = theme
    localStorage.setItem('theme', theme)
    setIsDark(!isDark)
  }

  return (
    <Button variant="outline-secondary" size="sm" onClick={toggle}>
      {isDark ? 'Light mode' : 'Dark mode'}
    </Button>
  )
}
