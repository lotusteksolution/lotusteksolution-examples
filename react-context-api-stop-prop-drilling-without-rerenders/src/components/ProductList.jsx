import Card from 'react-bootstrap/Card';
import Col from 'react-bootstrap/Col';
import Row from 'react-bootstrap/Row';
import { formatMoney, products } from '../products.js';
import { AddToCartButton } from './AddToCartButton.jsx';

export function ProductList() {
  return (
    <Row xs={1} sm={2} className="g-3">
      {products.map((product) => (
        <Col key={product.id}>
          <Card className="h-100 shadow-sm">
            <Card.Body>
              <Card.Title as="h3" className="h6">
                {product.name}
              </Card.Title>
              <div className="d-flex justify-content-between align-items-center">
                <span className="text-body-secondary">
                  {formatMoney(product.priceCents)}
                </span>
                <AddToCartButton product={product} />
              </div>
            </Card.Body>
          </Card>
        </Col>
      ))}
    </Row>
  );
}
