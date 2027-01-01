import { AuthGate } from "./AuthGate";
import { OrdersPage } from "./OrdersPage";

export function App() {
  return (
    <AuthGate>
      <OrdersPage />
    </AuthGate>
  );
}
