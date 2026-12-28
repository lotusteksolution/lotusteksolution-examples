import { Activity } from "react";
import { act, fireEvent, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import App from "./App";
import ConditionalApp from "./ConditionalApp";

const pause = vi.fn();

beforeEach(() => {
  pause.mockClear();
  // jsdom has no media playback, so stand in for the real pause().
  vi.spyOn(HTMLMediaElement.prototype, "pause").mockImplementation(pause);
});

afterEach(() => {
  vi.useRealTimers();
});

const open = (name: RegExp) =>
  fireEvent.click(screen.getByRole("button", { name }));

test("conditional rendering loses the form", async () => {
  const user = userEvent.setup();
  render(<ConditionalApp />);
  await user.click(screen.getByLabelText("mushrooms"));
  await user.type(screen.getByLabelText("Special request"), "Well done");

  await user.click(screen.getByRole("button", { name: "Cart" }));
  await user.click(screen.getByRole("button", { name: "Build pizza" }));

  expect(screen.getByLabelText("mushrooms")).not.toBeChecked();
  expect(screen.getByLabelText("Special request")).toHaveValue("");
});

test("Activity keeps React state and DOM state", async () => {
  const user = userEvent.setup();
  render(<App />);
  await user.click(screen.getByLabelText("mushrooms"));
  await user.type(screen.getByLabelText("Special request"), "Well done");

  await user.click(screen.getByRole("button", { name: /Cart \(/ }));
  expect(screen.getByLabelText("mushrooms")).not.toBeVisible();

  await user.click(screen.getByRole("button", { name: "Build pizza" }));
  expect(screen.getByLabelText("mushrooms")).toBeVisible();
  expect(screen.getByLabelText("mushrooms")).toBeChecked();
  expect(screen.getByLabelText("Special request")).toHaveValue("Well done");
});

test("a hidden panel still receives new props", () => {
  render(<App />);
  fireEvent.click(screen.getByLabelText("onions"));
  open(/Add to cart/);

  const item = screen.getByText("medium pizza: onions");
  expect(item).not.toBeVisible();
  open(/Cart \(1\)/);
  expect(item).toBeVisible();
});

test("changing the key resets the form after an order", () => {
  render(<App />);
  fireEvent.click(screen.getByLabelText("onions"));
  open(/Add to cart/);
  expect(screen.getByLabelText("onions")).not.toBeChecked();
});

test("Effects run only while the panel is visible", () => {
  vi.useFakeTimers();
  render(<App />);

  // Pre-rendered but hidden: the polling has not started.
  act(() => vi.advanceTimersByTime(9000));
  expect(screen.getByText("Status checked 0 times")).not.toBeVisible();

  open(/Track order/);
  act(() => vi.advanceTimersByTime(6000));
  expect(screen.getByText("Status checked 2 times")).toBeVisible();

  open(/Build pizza/);
  act(() => vi.advanceTimersByTime(9000));
  open(/Track order/);
  expect(screen.getByText("Status checked 2 times")).toBeVisible();
});

test("the video is paused when its panel is hidden", () => {
  render(<App />);
  open(/Track order/);
  expect(pause).not.toHaveBeenCalled();
  open(/Build pizza/);
  expect(pause).toHaveBeenCalledTimes(1);
});

test("the active prop from older tutorials hides nothing", () => {
  render(
    // @ts-expect-error Activity has no "active" prop
    <Activity active={false}>
      <p>Still here</p>
    </Activity>
  );
  expect(screen.getByText("Still here")).toBeVisible();
});

test("a text-only child renders nothing while hidden", () => {
  const { container } = render(<Activity mode="hidden">Just text</Activity>);
  expect(container).toHaveTextContent("");
  expect(container.innerHTML).not.toContain("Just text");
});
