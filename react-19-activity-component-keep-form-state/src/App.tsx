import { Activity, useState } from "react";
import BuildPizzaPanel, { type Pizza } from "./components/BuildPizzaPanel";
import CartSummaryPanel from "./components/CartSummaryPanel";
import KitchenVideo from "./components/KitchenVideo";
import OrderStatus from "./components/OrderStatus";

type Tab = "build" | "cart" | "track";

const VIDEO_URL =
  "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4";

export default function App() {
  const [tab, setTab] = useState<Tab>("build");
  const [items, setItems] = useState<Pizza[]>([]);

  function addToCart(pizza: Pizza) {
    setItems((prev) => [...prev, pizza]);
  }

  return (
    <main>
      <nav>
        <button onClick={() => setTab("build")}>Build pizza</button>
        <button onClick={() => setTab("cart")}>Cart ({items.length})</button>
        <button onClick={() => setTab("track")}>Track order</button>
      </nav>

      <Activity mode={tab === "build" ? "visible" : "hidden"}>
        {/* A new key after each order gives the next pizza a blank form. */}
        <BuildPizzaPanel key={items.length} onAdd={addToCart} />
      </Activity>

      <Activity mode={tab === "cart" ? "visible" : "hidden"}>
        <CartSummaryPanel items={items} />
      </Activity>

      <Activity mode={tab === "track" ? "visible" : "hidden"}>
        <OrderStatus />
        <KitchenVideo src={VIDEO_URL} />
      </Activity>
    </main>
  );
}
