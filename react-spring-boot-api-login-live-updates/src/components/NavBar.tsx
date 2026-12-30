import Container from 'react-bootstrap/Container'
import Nav from 'react-bootstrap/Nav'
import Navbar from 'react-bootstrap/Navbar'
import { Link, NavLink } from 'react-router'
import { ThemeToggle } from './ThemeToggle'
import { UserMenu } from './UserMenu'

export function NavBar() {
  return (
    <Navbar expand="md" className="bg-body border-bottom" sticky="top">
      <Container>
        <Navbar.Brand as={Link} to="/" className="fw-bold text-primary">
          Acme Sales
        </Navbar.Brand>
        <Navbar.Toggle aria-controls="main-nav" />
        <Navbar.Collapse id="main-nav">
          <Nav className="me-auto">
            <Nav.Link as={NavLink} to="/" end>
              Home
            </Nav.Link>
            <Nav.Link as={NavLink} to="/dashboard">
              Dashboard
            </Nav.Link>
          </Nav>
          <div className="d-flex align-items-center gap-2">
            <ThemeToggle />
            <UserMenu />
          </div>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  )
}
