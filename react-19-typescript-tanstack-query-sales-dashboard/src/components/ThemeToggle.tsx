import { useState } from 'react'

export function ThemeToggle() {
  const [isDark, setIsDark] = useState(document.documentElement.dataset.theme === 'dark')

  function toggle() {
    const theme = isDark ? 'light' : 'dark'
    document.documentElement.dataset.theme = theme
    localStorage.setItem('theme', theme)
    setIsDark(!isDark)
  }

  return (
    <button
      type="button"
      onClick={toggle}
      className="rounded-lg border border-line bg-surface px-3 py-2 text-sm font-medium"
    >
      {isDark ? 'Use light mode' : 'Use dark mode'}
    </button>
  )
}
