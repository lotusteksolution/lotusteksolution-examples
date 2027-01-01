import { Container, Nav, Navbar } from 'react-bootstrap';
import { NavLink, Outlet } from 'react-router';

export default function App() {
  return (
    <div className="min-vh-100 bg-light">
      <Navbar bg="dark" data-bs-theme="dark" expand="md" className="mb-4">
        <Container>
          <Navbar.Brand as={NavLink} to="/">
            DeployPulse
          </Navbar.Brand>
          <Navbar.Toggle aria-controls="main-nav" />
          <Navbar.Collapse id="main-nav">
            <Nav className="me-auto">
              <Nav.Link as={NavLink} to="/" end>
                Dashboard
              </Nav.Link>
              <Nav.Link as={NavLink} to="/projects">
                Projects
              </Nav.Link>
              <Nav.Link as={NavLink} to="/projects/42/settings">
                Deep Link Demo
              </Nav.Link>
              <Nav.Link as={NavLink} to="/users/jane.doe">
                Dotted Route
              </Nav.Link>
            </Nav>
          </Navbar.Collapse>
        </Container>
      </Navbar>

      <Container className="pb-5">
        <Outlet />
      </Container>
    </div>
  );
}
