"use client";

import { useState, type ReactNode } from "react";

export default function Panel({ title, children }: { title: string; children: ReactNode }) {
  const [open, setOpen] = useState(false);

  return (
    <>
      <button className="btn btn-outline-secondary btn-sm" aria-expanded={open} onClick={() => setOpen(!open)}>
        {title}
      </button>
      <div className="mt-3" hidden={!open}>
        {children}
      </div>
    </>
  );
}
