import type { ReactNode } from 'react'
import { ThemeToggle } from './ThemeToggle'

const links = [
  { href: '#overview', label: 'Overview' },
  { href: '#charts', label: 'Charts' },
  { href: '#orders', label: 'Orders' },
]

export function Layout({ children }: { children: ReactNode }) {
  return (
    <div className="flex min-h-screen flex-col md:flex-row">
      <aside className="border-b border-line bg-surface p-4 md:w-56 md:border-r md:border-b-0 md:p-5">
        <p className="mb-2 text-lg font-bold text-brand md:mb-6">Acme Sales</p>
        <nav aria-label="Main" className="flex gap-1 md:flex-col">
          {links.map((link) => (
            <a key={link.href} href={link.href} className="rounded-lg px-3 py-2 hover:bg-page">
              {link.label}
            </a>
          ))}
        </nav>
      </aside>
      <main className="min-w-0 flex-1 p-4 md:p-6">
        <header className="mb-6 flex flex-wrap items-center justify-between gap-3">
          <h1 className="text-2xl font-bold">Sales Dashboard</h1>
          <ThemeToggle />
        </header>
        <div className="space-y-6">{children}</div>
      </main>
    </div>
  )
}
