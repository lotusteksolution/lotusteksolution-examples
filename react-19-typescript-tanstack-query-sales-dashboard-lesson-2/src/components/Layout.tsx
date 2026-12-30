import type { ReactNode } from 'react'

const links = [
  { href: '#overview', label: 'Overview' },
  { href: '#charts', label: 'Charts' },
  { href: '#orders', label: 'Orders' },
]

export function Layout({ children }: { children: ReactNode }) {
  return (
    <div className="flex min-h-screen">
      <aside className="w-56 border-r border-line bg-surface p-5">
        <p className="mb-6 text-lg font-bold text-brand">Acme Sales</p>
        <nav aria-label="Main" className="flex flex-col gap-1">
          {links.map((link) => (
            <a key={link.href} href={link.href} className="rounded-lg px-3 py-2 hover:bg-page">
              {link.label}
            </a>
          ))}
        </nav>
      </aside>
      <main className="flex-1 p-6">
        <header className="mb-6">
          <h1 className="text-2xl font-bold">Sales Dashboard</h1>
        </header>
        <div className="space-y-6">{children}</div>
      </main>
    </div>
  )
}
