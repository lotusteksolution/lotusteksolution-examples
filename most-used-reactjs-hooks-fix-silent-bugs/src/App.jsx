import { useCallback, useReducer, useState } from 'react';
import { Col, Container, Form, Navbar, Row } from 'react-bootstrap';
import Cart from './Cart.jsx';
import { cartReducer } from './cartReducer.js';
import { LocaleContext } from './LocaleContext.js';
import ProductSearch from './ProductSearch.jsx';

export default function App() {
  const [locale, setLocale] = useState('en-US');
  const [cart, dispatch] = useReducer(cartReducer, []);

  const addToCart = useCallback((product, quantity) => {
    dispatch({ type: 'added', product, quantity });
  }, []);

  return (
    <LocaleContext value={locale}>
      <Navbar bg="dark" data-bs-theme="dark" className="mb-4">
        <Container>
          <Navbar.Brand>Desk Shop</Navbar.Brand>
          <Form.Select
            className="w-auto"
            aria-label="Price format"
            value={locale}
            onChange={(e) => setLocale(e.target.value)}
          >
            <option value="en-US">English (US)</option>
            <option value="de-DE">Deutsch</option>
          </Form.Select>
        </Container>
      </Navbar>
      <Container>
        <Row className="g-4">
          <Col lg={7}><ProductSearch onAdd={addToCart} /></Col>
          <Col lg={5}><Cart cart={cart} dispatch={dispatch} /></Col>
        </Row>
      </Container>
    </LocaleContext>
  );
}
