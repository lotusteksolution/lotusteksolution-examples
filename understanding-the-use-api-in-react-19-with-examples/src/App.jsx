import Container from 'react-bootstrap/Container';
import Navbar from 'react-bootstrap/Navbar';
import { CurrentUserProvider } from './CurrentUserContext.jsx';
import UserPanel from './UserPanel.jsx';

export default function App() {
  return (
    <CurrentUserProvider>
      <Navbar bg="dark" data-bs-theme="dark" className="mb-4">
        <Container>
          <Navbar.Brand>Team directory</Navbar.Brand>
        </Container>
      </Navbar>
      <Container>
        <UserPanel />
      </Container>
    </CurrentUserProvider>
  );
}
