import { useState } from 'react';
import Card from 'react-bootstrap/Card';
import Col from 'react-bootstrap/Col';
import Container from 'react-bootstrap/Container';
import Nav from 'react-bootstrap/Nav';
import Navbar from 'react-bootstrap/Navbar';
import Row from 'react-bootstrap/Row';
import ReviewPanel from './ReviewPanel.jsx';
import SearchDeferred from './SearchDeferred.jsx';
import SearchNaive from './SearchNaive.jsx';
import SearchTransition from './SearchTransition.jsx';

const VERSIONS = {
  naive: { label: 'Naive transition', Search: SearchNaive },
  transition: { label: 'useTransition', Search: SearchTransition },
  deferred: { label: 'useDeferredValue', Search: SearchDeferred },
};

export default function App() {
  const [version, setVersion] = useState('naive');
  const { Search } = VERSIONS[version];

  return (
    <>
      <Navbar bg="dark" data-bs-theme="dark" className="mb-4">
        <Container>
          <Navbar.Brand>Concurrent search</Navbar.Brand>
        </Container>
      </Navbar>
      <Container>
        <Row className="g-4">
          <Col md={8}>
            <Card className="shadow-sm">
              <Card.Header>
                <Nav variant="tabs" activeKey={version} onSelect={setVersion}>
                  {Object.entries(VERSIONS).map(([key, { label }]) => (
                    <Nav.Item key={key}>
                      <Nav.Link eventKey={key}>{label}</Nav.Link>
                    </Nav.Item>
                  ))}
                </Nav>
              </Card.Header>
              <Card.Body>
                <Search />
              </Card.Body>
            </Card>
          </Col>
          <Col md={4}>
            <Card className="shadow-sm">
              <Card.Header>Reviews</Card.Header>
              <Card.Body>
                <ReviewPanel />
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </>
  );
}
