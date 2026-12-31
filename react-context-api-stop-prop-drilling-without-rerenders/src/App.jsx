import Col from 'react-bootstrap/Col';
import Container from 'react-bootstrap/Container';
import Row from 'react-bootstrap/Row';
import { CartSummary } from './components/CartSummary.jsx';
import { ProductList } from './components/ProductList.jsx';
import { ShopNavbar } from './components/ShopNavbar.jsx';

export default function App() {
  return (
    <>
      <ShopNavbar />
      <Container>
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
