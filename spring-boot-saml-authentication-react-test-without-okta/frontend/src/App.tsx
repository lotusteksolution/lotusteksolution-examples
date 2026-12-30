import { useEffect, useState } from 'react';
import { Alert, Badge, Button, Card, Container, Navbar, Spinner } from 'react-bootstrap';
import { fetchMe, LOGIN_URL, logout, type Me } from './api';
import Payroll from './Payroll';

type Session =
  | { state: 'loading' }
  | { state: 'error' }
  | { state: 'anonymous' }
  | { state: 'signedIn'; me: Me };

export default function App() {
  const [session, setSession] = useState<Session>({ state: 'loading' });

  useEffect(() => {
    fetchMe()
      .then((me) => setSession(me ? { state: 'signedIn', me } : { state: 'anonymous' }))
      .catch(() => setSession({ state: 'error' }));
  }, []);

  async function handleLogout() {
    try {
      await logout();
      setSession({ state: 'anonymous' });
    } catch {
      setSession({ state: 'error' });
    }
  }

  if (session.state === 'loading') {
    return <Spinner className="d-block mx-auto mt-5" role="status" aria-label="Loading" />;
  }
  if (session.state === 'error') {
    return <Alert variant="danger" className="m-5">The server did not answer. Please reload.</Alert>;
  }
  if (session.state === 'anonymous') {
    return <SignIn />;
  }

  const { me } = session;
  return (
    <>
      <Navbar bg="primary" data-bs-theme="dark">
        <Container>
          <Navbar.Brand>Employee dashboard</Navbar.Brand>
          <Button variant="outline-light" size="sm" onClick={handleLogout}>
            Sign out
          </Button>
        </Container>
      </Navbar>
      <Container className="py-4">
        <h1 className="h3">Hello, {me.displayName}</h1>
        <p className="text-body-secondary">
          {me.username}{' '}
          {me.roles.map((role) => (
            <Badge key={role} bg="secondary" className="me-1">
              {role.replace('ROLE_', '')}
            </Badge>
          ))}
        </p>
        {me.roles.includes('ROLE_PAYROLL') && <Payroll />}
      </Container>
    </>
  );
}

function SignIn() {
  const failed = new URLSearchParams(window.location.search).get('error') === 'saml';
  return (
    <Container className="py-5" style={{ maxWidth: 420 }}>
      <Card className="shadow-sm">
        <Card.Body className="p-4 text-center">
          <Card.Title as="h1">Employee dashboard</Card.Title>
          {failed && <Alert variant="danger">Sign-in failed. Please try again.</Alert>}
          <Button href={LOGIN_URL} className="mt-3 w-100">
            Sign in with company account
          </Button>
        </Card.Body>
      </Card>
    </Container>
  );
}
