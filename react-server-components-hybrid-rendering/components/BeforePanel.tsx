"use client";

import { useState } from "react";
import type { Product } from "@/lib/products";
import ProductGuide from "./ProductGuide"; // now client code, and so is marked

export default function BeforePanel({ product }: { product: Product }) {
  const [open, setOpen] = useState(false);

  return (
    <>
      <button className="btn btn-outline-secondary btn-sm" aria-expanded={open} onClick={() => setOpen(!open)}>
        Setup guide
      </button>
      <div className="mt-3" hidden={!open}>
        <ProductGuide markdown={product.guide} />
      </div>
    </>
  );
}
