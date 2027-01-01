"use client";

import { useState } from "react";

export default function AddToCart({ name }: { name: string }) {
  const [count, setCount] = useState(0);

  return (
    <button className="btn btn-primary btn-sm" aria-label={`Add ${name} to cart`} onClick={() => setCount(count + 1)}>
      Add to cart ({count})
    </button>
  );
}
