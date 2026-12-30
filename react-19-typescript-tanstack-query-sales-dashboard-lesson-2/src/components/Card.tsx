import type { ReactNode } from 'react'

type CardProps = {
  id?: string
  title: string
  children: ReactNode
}

export function Card({ id, title, children }: CardProps) {
  return (
    <section id={id} className="rounded-xl border border-line bg-surface p-5">
      <h2 className="mb-4 font-semibold">{title}</h2>
      {children}
    </section>
  )
}
