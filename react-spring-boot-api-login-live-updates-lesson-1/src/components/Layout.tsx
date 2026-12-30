import type { ReactNode } from 'react'
import Container from 'react-bootstrap/Container'
import { NavBar } from './NavBar'

export function Layout({ children }: { children: ReactNode }) {
  return (
    <>
      <NavBar />
      <Container as="main" className="py-4">
        {children}
      </Container>
    </>
  )
}
