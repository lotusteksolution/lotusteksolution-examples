import { useState } from 'react'

const links = [
  { href: '#home', label: 'Home' },
  { href: '#features', label: 'Features' },
]

export default function Navbar() {
  const [open, setOpen] = useState(false)

  return (
    <nav className="flex flex-wrap items-center justify-between bg-gray-800 p-4 text-white">
      <span className="text-xl font-bold">MyApp</span>

      <button
        type="button"
        className="cursor-pointer rounded-lg px-3 py-1 hover:bg-gray-700 sm:hidden"
        aria-expanded={open}
        aria-controls="main-menu"
        onClick={() => setOpen(!open)}
      >
        Menu
      </button>

      <ul
        id="main-menu"
        className={`${open ? 'flex' : 'hidden'} w-full flex-col gap-4 pt-4 sm:flex sm:w-auto sm:flex-row sm:pt-0`}
      >
        {links.map((link) => (
          <li key={link.href}>
            <a href={link.href} className="hover:underline">
              {link.label}
            </a>
          </li>
        ))}
      </ul>
    </nav>
  )
}
