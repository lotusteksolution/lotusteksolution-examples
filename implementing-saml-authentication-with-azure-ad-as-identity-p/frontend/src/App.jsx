import { useEffect, useState } from "react";
import { Alert, Badge, Button, Card, Container, Navbar, Spinner } from "react-bootstrap";
import { getMe, post } from "./api.js";
import AnnouncementForm from "./AnnouncementForm.jsx";

export default function App() {
  const [me, setMe] = useState(undefined);
  const [error, setError] = useState("");

  useEffect(() => {
    getMe().then(setMe, (e) => setError(e.message));
  }, []);

  async function logout() {
    const response = await post("/logout");
    if (response.ok) setMe(null);
    else setError("Sign-out failed: " + response.status);
  }

  return (
    <>
      <Navbar bg="primary" data-bs-theme="dark">
        <Container>
          <Navbar.Brand>Employee portal</Navbar.Brand>
          {me && <Button variant="outline-light" onClick={logout}>Sign out</Button>}
        </Container>
      </Navbar>
      <Container className="py-4">
        {error && <Alert variant="danger">{error}</Alert>}
        {me === undefined && !error && <Spinner aria-label="Loading" />}
        {me === null && <SignIn />}
        {me && <Profile me={me} />}
      </Container>
    </>
  );
}

function SignIn() {
  return (
    <Card body className="text-center shadow-sm">
      <h2 className="h4">You are signed out</h2>
      {/* A real link: the browser must leave the page, so fetch() cannot do this. */}
      <Button href="/saml2/authenticate/entra">Sign in with Microsoft</Button>
    </Card>
  );
}

function Profile({ me }) {
  return (
    <>
      <Card body className="mb-4 shadow-sm">
        <h2 className="h4">{me.name ?? me.username}</h2>
        <p className="text-body-secondary">{me.email}</p>
        {me.roles.map((role) => <Badge key={role} className="me-1">{role}</Badge>)}
      </Card>
      {me.roles.includes("ADMIN") && <AnnouncementForm />}
    </>
  );
}
