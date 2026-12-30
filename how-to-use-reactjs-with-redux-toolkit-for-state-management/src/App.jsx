import { Col, Container, Row } from 'react-bootstrap';
import CartSummary from './features/cart/CartSummary';
import ProductList from './features/products/ProductList';
import ShopNavbar from './ShopNavbar';

export default function App() {
  return (
    <>
      <ShopNavbar />
      <Container className="py-4">
        <Row className="g-4">
          <Col lg={8}>
            <ProductList />
          </Col>
          <Col lg={4}>
            <CartSummary />
          </Col>
        </Row>
      </Container>
    </>
  );
}
