import { Card, Col, Container, Navbar, Row } from 'react-bootstrap';
import { LikeCounter } from './LikeCounter.jsx';
import { PriceTag } from './PriceTag.jsx';
import { SearchForm } from './SearchForm.jsx';
import { Stopwatch } from './Stopwatch.jsx';
import { TrackList } from './TrackList.jsx';
import { RenderCounter } from './broken/RenderCounter.jsx';
import { StaleCounter } from './broken/StaleCounter.jsx';
import { usePreviousRef } from './broken/usePreviousRef.js';
import { usePrevious } from './usePrevious.js';

const TRACKS = Array.from({ length: 20 }, (_, i) => ({
  id: i + 1,
  title: `Track ${i + 1}`,
}));

const DEMOS = [
  { title: 'Broken: a ref on the screen', body: <StaleCounter /> },
  { title: 'Fixed: state on the screen', body: <LikeCounter /> },
  { title: 'Broken: render counter',body: <RenderCounter /> },
  { title: 'Focus an input', body: <SearchForm /> },
  { title: 'Stopwatch', body: <Stopwatch /> },
  { title: 'Previous value (broken, ref)', body: <PriceTag usePrev={usePreviousRef} /> },
  { title: 'Previous value (fixed, state)', body: <PriceTag usePrev={usePrevious} /> },
  { title: 'Scroll to a list item', body: <TrackList tracks={TRACKS} /> },
];

export function App() {
  return (
    <>
      <Navbar bg="dark" data-bs-theme="dark" className="mb-4">
        <Container>
          <Navbar.Brand>React useRef examples</Navbar.Brand>
        </Container>
      </Navbar>
      <Container>
        <Row xs={1} md={2} className="g-4 mb-4">
          {DEMOS.map(({ title, body }) => (
            <Col key={title}>
              <Card className="h-100 shadow-sm">
                <Card.Header>{title}</Card.Header>
                <Card.Body>{body}</Card.Body>
              </Card>
            </Col>
          ))}
        </Row>
      </Container>
    </>
  );
}
