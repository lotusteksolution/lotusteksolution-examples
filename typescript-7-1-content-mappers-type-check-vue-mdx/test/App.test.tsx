import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { App } from "../src/App.tsx";

describe("App", () => {
  it("renders the MDX page with its Callout component", () => {
    render(<App />);
    expect(screen.getByRole("heading", { name: "Getting started" })).toBeDefined();
    expect(screen.getByText("The Starter plan includes 5 seats.")).toBeDefined();
    expect(screen.getByRole("note").getAttribute("data-tone")).toBe("warning");
  });
});
