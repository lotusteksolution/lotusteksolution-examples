import { Badge, Container, Navbar } from 'react-bootstrap';
import { useSelector } from 'react-redux';
import { selectCartCount } from './features/cart/cartSlice';

export default function ShopNavbar() {
  const count = useSelector(selectCartCount);

  return (
    <Navbar bg="dark" data-bs-theme="dark">
      <Container>
        <Navbar.Brand>Desk Shop</Navbar.Brand>
        <Navbar.Text>
          Cart <Badge data-testid="cart-count">{count}</Badge>
        </Navbar.Text>
      </Container>
    </Navbar>
  );
}
