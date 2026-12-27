import type { ReactNode } from "react";

export type CalloutProps = {
  tone: "info" | "warning";
  title: string;
  children: ReactNode;
};

export function Callout({ tone, title, children }: CalloutProps) {
  return (
    <aside role="note" data-tone={tone}>
      <strong>{title}</strong>
      <div>{children}</div>
    </aside>
  );
}
