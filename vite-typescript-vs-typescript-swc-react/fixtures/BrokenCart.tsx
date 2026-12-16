import { CartSummary } from '../src/CartSummary.tsx'

// Type error on purpose: unitPrice must be a number.
export function BrokenCart() {
  return <CartSummary unitPrice="9.50" />
}
