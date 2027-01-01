import { useState } from 'react';
import { Button, ButtonGroup, Container, Navbar } from 'react-bootstrap';
import UserProfile from './UserProfile.jsx';

export default function App() {
  const [userId, setUserId] = useState(1);

  return (
    <>
      <Navbar className="bg-body-tertiary border-bottom mb-4">
        <Container>
          <Navbar.Brand>User directory</Navbar.Brand>
          <ButtonGroup>
            {[1, 2, 3].map((id) => (
              <Button
                key={id}
                variant={id === userId ? 'primary' : 'outline-primary'}
                onClick={() => setUserId(id)}
              >
                User {id}
              </Button>
            ))}
          </ButtonGroup>
        </Container>
      </Navbar>
      <Container>
        <UserProfile userId={userId} />
      </Container>
    </>
  );
}
