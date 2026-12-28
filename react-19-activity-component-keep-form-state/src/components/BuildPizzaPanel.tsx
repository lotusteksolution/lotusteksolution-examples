import { useState } from "react";

export type Pizza = { size: string; toppings: string[] };

const TOPPINGS = ["pepperoni", "mushrooms", "onions", "sausage"];

export default function BuildPizzaPanel({
  onAdd,
}: {
  onAdd: (pizza: Pizza) => void;
}) {
  const [size, setSize] = useState("medium");
  const [toppings, setToppings] = useState<string[]>([]);

  function toggleTopping(topping: string) {
    setToppings((prev) =>
      prev.includes(topping)
        ? prev.filter((t) => t !== topping)
        : [...prev, topping]
    );
  }

  return (
    <section>
      <h2>Build your pizza</h2>

      <label>
        Size{" "}
        <select value={size} onChange={(e) => setSize(e.target.value)}>
          <option value="small">Small</option>
          <option value="medium">Medium</option>
          <option value="large">Large</option>
        </select>
      </label>

      <fieldset>
        <legend>Toppings</legend>
        {TOPPINGS.map((t) => (
          <label key={t}>
            <input
              type="checkbox"
              checked={toppings.includes(t)}
              onChange={() => toggleTopping(t)}
            />
            {t}
          </label>
        ))}
      </fieldset>

      {/* Uncontrolled on purpose: this text lives only in the DOM. */}
      <label>
        Special request
        <textarea name="request" placeholder="Extra crispy crust..." />
      </label>

      <button onClick={() => onAdd({ size, toppings })}>Add to cart</button>
    </section>
  );
}
