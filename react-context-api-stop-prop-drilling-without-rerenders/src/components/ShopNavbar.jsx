import Badge from 'react-bootstrap/Badge';
import Button from 'react-bootstrap/Button';
import Container from 'react-bootstrap/Container';
import Navbar from 'react-bootstrap/Navbar';
import { useAuth } from '../context/AuthContext.jsx';
import { useCartItems } from '../context/CartContext.jsx';
import { countItems } from '../context/cartReducer.js';
import { useTheme } from '../context/ThemeContext.jsx';

function ThemeButton() {
  const { theme, toggleTheme } = useTheme();

  return (
    <Button variant="outline-secondary" size="sm" onClick={toggleTheme}>
      {theme === 'light' ? 'Dark mode' : 'Light mode'}
    </Button>
  );
}

function LoginButton() {
  const { user, login, logout } = useAuth();

  if (user) {
    return (
      <Button variant="outline-primary" size="sm" onClick={logout}>
        Log out {user.name}
      </Button>
    );
  }

  return (
    <Button size="sm" onClick={() => login({ name: 'Linh' })}>
      Log in
    </Button>
  );
}

function CartBadge() {
  const items = useCartItems();

  return <Badge bg="success">Cart: {countItems(items)}</Badge>;
}

export function ShopNavbar() {
  return (
    <Navbar className="bg-body-tertiary border-bottom mb-4">
      <Container>
        <Navbar.Brand>Desk Shop</Navbar.Brand>
        <div className="d-flex align-items-center gap-2">
          <CartBadge />
          <ThemeButton />
          <LoginButton />
        </div>
      </Container>
    </Navbar>
  );
}
