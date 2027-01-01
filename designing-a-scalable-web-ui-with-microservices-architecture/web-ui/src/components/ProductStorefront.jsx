import { useEffect, useState } from 'react';
import { Alert, Badge, Button, ButtonGroup, Card, Col, Container, Navbar, Row, Spinner } from 'react-bootstrap';
import { fetchProductPage } from '../api/productBffClient.js';
import InventoryPanel from './InventoryPanel.jsx';
import ReviewsPanel from './ReviewsPanel.jsx';
import SectionBoundary from './SectionBoundary.jsx';

const FEATURED_PRODUCTS = [
  { id: 'kb-75', label: 'Keyboard 75%' },
  { id: 'mouse-pro', label: 'Wireless Mouse' },
];

export default function ProductStorefront({
  initialProductId = 'kb-75',
  ReviewsComponent = ReviewsPanel,
}) {
  const [selectedId, setSelectedId] = useState(initialProductId);
  const [pageData, setPageData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [cartCount, setCartCount] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setError(null);

    fetchProductPage(selectedId, { signal: controller.signal })
      .then((data) => {
        setPageData(data);
        setLoading(false);
      })
      .catch((err) => {
        if (err.name === 'AbortError') {
          return;
        }
        setError(err.message);
        setLoading(false);
      });

    return () => controller.abort();
  }, [selectedId]);

  const formatPrice = (cents) => `$${(cents / 100).toFixed(2)}`;

  return (
    <>
      <Navbar bg="dark" variant="dark" className="mb-4">
        <Container>
          <Navbar.Brand>Lotus Hardware Store</Navbar.Brand>
          <Badge bg="warning" text="dark">
            Cart: {cartCount}
          </Badge>
        </Container>
      </Navbar>

      <Container className="pb-5">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <ButtonGroup aria-label="Select product">
            {FEATURED_PRODUCTS.map((item) => (
              <Button
                key={item.id}
                variant={selectedId === item.id ? 'primary' : 'outline-primary'}
                onClick={() => setSelectedId(item.id)}
              >
                {item.label}
              </Button>
            ))}
          </ButtonGroup>

          {pageData?.degraded && (
            <Badge bg="warning" text="dark">
              Partial data mode
            </Badge>
          )}
        </div>

        {loading && (
          <div className="text-center py-5">
            <Spinner animation="border" role="status" />
          </div>
        )}

        {!loading && error && (
          <Alert variant="danger" role="alert">
            {error}
          </Alert>
        )}

        {!loading && !error && pageData && (
          <>
            <Row className="g-4 mb-4">
              <Col md={8}>
                <Card className="shadow-sm h-100">
                  <Card.Body>
                    <Card.Title as="h2">{pageData.product.name}</Card.Title>
                    <h4 className="text-primary mb-3">
                      {formatPrice(pageData.product.priceCents)}
                    </h4>
                    <Card.Text>{pageData.product.description}</Card.Text>
                  </Card.Body>
                </Card>
              </Col>

              <Col md={4}>
                <SectionBoundary sectionName="Inventory panel" key={`inv-${selectedId}`}>
                  <InventoryPanel
                    inventory={pageData.inventory}
                    onAddToCart={() => setCartCount((c) => c + 1)}
                  />
                </SectionBoundary>
              </Col>
            </Row>

            <SectionBoundary sectionName="Customer reviews" key={`rev-${selectedId}`}>
              <ReviewsComponent reviews={pageData.reviews} />
            </SectionBoundary>
          </>
        )}
      </Container>
    </>
  );
}
