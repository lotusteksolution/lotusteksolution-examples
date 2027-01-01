import { Col, Container, Navbar, Row } from 'react-bootstrap';
import CategoryFetcher from './CategoryFetcher.jsx';
import UserList from './UserList.jsx';
import WindowWidth from './WindowWidth.jsx';

export default function App() {
  return (
    <>
      <Navbar bg="dark" data-bs-theme="dark" className="mb-4">
        <Container>
          <Navbar.Brand>useEffect fetch demo</Navbar.Brand>
          <Navbar.Text>
            <WindowWidth />
          </Navbar.Text>
        </Container>
      </Navbar>
      <Container>
        <Row className="g-4">
          <Col lg={5}>
            <UserList />
          </Col>
          <Col lg={7}>
            <CategoryFetcher />
          </Col>
        </Row>
      </Container>
    </>
  );
}
