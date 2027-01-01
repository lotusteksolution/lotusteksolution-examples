import { Col, Container, Navbar, Row } from 'react-bootstrap';
import CounterReuseDemo from './components/CounterReuseDemo.jsx';
import TaskListKeyDemo from './components/TaskListKeyDemo.jsx';
import RecipientComposerDemo from './components/RecipientComposerDemo.jsx';
import NestedComponentDemo from './components/NestedComponentDemo.jsx';

export default function App() {
  return (
    <>
      <Navbar bg="dark" variant="dark" className="mb-4">
        <Container>
          <Navbar.Brand>ReactJS Virtual DOM Diff Lab</Navbar.Brand>
        </Container>
      </Navbar>

      <Container className="pb-5">
        <p className="text-muted mb-4">
          Each card demonstrates a React reconciliation rule: minimal DOM
          patching, stable list keys, intentional state resets, and why nested
          component definitions wipe DOM nodes.
        </p>

        <Row className="g-4">
          <Col md={6}>
            <CounterReuseDemo />
          </Col>
          <Col md={6}>
            <TaskListKeyDemo />
          </Col>
          <Col md={6}>
            <RecipientComposerDemo />
          </Col>
          <Col md={6}>
            <NestedComponentDemo />
          </Col>
        </Row>
      </Container>
    </>
  );
}
