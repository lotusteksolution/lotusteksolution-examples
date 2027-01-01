import { Badge, Button, Card, Col, Form, Row } from "react-bootstrap";
import { REGIONS } from "../data/salesStream.js";

export default function FilterControls({
  filters,
  onRegionChange,
  onProductChange,
  onReset,
  paused,
  onTogglePause,
  isUpdating,
}) {
  return (
    <Card className="shadow-sm border-0 mb-4">
      <Card.Body>
        <Row className="g-3 align-items-end">
          <Col md={4}>
            <Form.Group controlId="region-filter">
              <Form.Label className="fw-semibold">Region</Form.Label>
              <Form.Select
                value={filters.region}
                onChange={(e) => onRegionChange(e.target.value)}
              >
                <option value="">All regions</option>
                {REGIONS.map((region) => (
                  <option key={region} value={region}>
                    {region}
                  </option>
                ))}
              </Form.Select>
            </Form.Group>
          </Col>

          <Col md={5}>
            <Form.Group controlId="product-filter">
              <Form.Label className="fw-semibold">Product search</Form.Label>
              <Form.Control
                type="search"
                placeholder="Type a product name (e.g. Pipeline)..."
                value={filters.product}
                onChange={(e) => onProductChange(e.target.value)}
              />
            </Form.Group>
          </Col>

          <Col md={3} className="d-flex gap-2 justify-content-md-end">
            <Button variant="outline-secondary" onClick={onReset}>
              Reset
            </Button>
            <Button
              variant={paused ? "success" : "outline-primary"}
              onClick={onTogglePause}
            >
              {paused ? "Resume Feed" : "Pause Feed"}
            </Button>
          </Col>
        </Row>

        {isUpdating && (
          <div className="mt-2">
            <Badge bg="info" text="dark">
              Updating charts and table...
            </Badge>
          </div>
        )}
      </Card.Body>
    </Card>
  );
}
