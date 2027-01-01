import { createContext, useContext, useEffect, useState } from "react";
import { Alert, Card, Container, Spinner } from "react-bootstrap";
import { LOGIN_URL } from "./api";

const UserContext = createContext(null);
export const useUser = () => useContext(UserContext);

async function loadUser() {
  const response = await fetch("/bff/me");
  if (response.status === 401) return { status: "anonymous" };
  if (!response.ok) return { status: "error" };
  return { status: "ready", user: await response.json() };
}

export function AuthGate({ children }) {
  const [auth, setAuth] = useState({ status: "loading" });

  useEffect(() => {
    let ignore = false;
    loadUser()
      .catch(() => ({ status: "error" }))
      .then((next) => {
        if (!ignore) setAuth(next);
      });
    return () => {
      ignore = true;
    };
  }, []);

  if (auth.status === "loading") {
    return (
      <Container className="py-5 text-center">
        <Spinner animation="border" role="status" />
        <p className="mt-2 text-muted">Checking session...</p>
      </Container>
    );
  }

  if (auth.status === "error") {
    return (
      <Container className="py-5" style={{ maxWidth: 480 }}>
        <Alert variant="danger">We can&apos;t reach the server. Try again.</Alert>
      </Container>
    );
  }

  if (auth.status === "anonymous") {
    return (
      <Container className="py-5" style={{ maxWidth: 420 }}>
        <Card className="shadow-sm">
          <Card.Body className="text-center p-4">
            <Card.Title className="mb-3">Shop Portal</Card.Title>
            <Card.Text className="text-muted">
              Sign in through the gateway to view your orders.
            </Card.Text>
            <a href={LOGIN_URL} className="btn btn-primary btn-lg">
              Log in
            </a>
          </Card.Body>
        </Card>
      </Container>
    );
  }

  return <UserContext value={auth.user}>{children}</UserContext>;
}
