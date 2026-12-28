import type { Pizza } from "./BuildPizzaPanel";

export default function CartSummaryPanel({ items }: { items: Pizza[] }) {
  return (
    <section>
      <h2>Your cart</h2>
      {items.length === 0 && <p>Your cart is empty.</p>}
      <ul>
        {items.map((pizza, i) => (
          <li key={i}>
            {pizza.size} pizza: {pizza.toppings.join(", ") || "plain"}
          </li>
        ))}
      </ul>
    </section>
  );
}
