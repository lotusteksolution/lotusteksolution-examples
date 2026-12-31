import { AuthProvider } from './AuthContext.jsx';
import { CartProvider } from './CartContext.jsx';
import { ThemeProvider } from './ThemeContext.jsx';

export function AppProviders({ children, initialUser, initialItems }) {
  return (
    <ThemeProvider>
      <AuthProvider initialUser={initialUser}>
        <CartProvider initialItems={initialItems}>{children}</CartProvider>
      </AuthProvider>
    </ThemeProvider>
  );
}
