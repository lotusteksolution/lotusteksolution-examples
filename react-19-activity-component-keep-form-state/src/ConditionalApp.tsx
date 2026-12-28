import { useState } from "react";
import BuildPizzaPanel from "./components/BuildPizzaPanel";
import CartSummaryPanel from "./components/CartSummaryPanel";

// The "before" version: switching tabs throws the pizza away.
export default function ConditionalApp() {
  const [tab, setTab] = useState<"build" | "cart">("build");

  return (
    <main>
      <button onClick={() => setTab("build")}>Build pizza</button>
      <button onClick={() => setTab("cart")}>Cart</button>

      {tab === "build" && <BuildPizzaPanel onAdd={() => {}} />}
      {tab === "cart" && <CartSummaryPanel items={[]} />}
    </main>
  );
}
