import { act, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import SalesDashboard from "../components/SalesDashboard.jsx";

function createControllableSocket() {
  const sockets = [];

  class MockWebSocket {
    constructor(url) {
      this.url = url;
      this.closed = false;
      sockets.push(this);
    }

    emitOpen() {
      this.onopen?.();
    }

    emitSales(payload) {
      this.onmessage?.({ data: JSON.stringify(payload) });
    }

    close() {
      this.closed = true;
    }
  }

  return { MockWebSocket, sockets };
}

const SEED_SALES = [
  { id: "1", region: "North", product: "Data Pipeline", sales: 400 },
  { id: "2", region: "South", product: "Cloud Backup", sales: 250 },
  { id: "3", region: "North", product: "Analytics Suite", sales: 600 },
];

describe("SalesDashboard concurrent rendering", () => {
  let pendingFrames;

  beforeEach(() => {
    pendingFrames = [];
    vi.spyOn(globalThis, "requestAnimationFrame").mockImplementation((cb) => {
      pendingFrames.push(cb);
      return pendingFrames.length;
    });
    vi.spyOn(globalThis, "cancelAnimationFrame").mockImplementation(() => {});
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("applies active filters to new real-time WebSocket updates without stale state", async () => {
    const user = userEvent.setup();
    const { MockWebSocket, sockets } = createControllableSocket();

    render(
      <SalesDashboard
        url="wss://example.test/sales"
        initialData={SEED_SALES}
        WebSocketImpl={MockWebSocket}
      />
    );

    act(() => {
      sockets[0].emitOpen();
    });

    // User filters to North region
    await user.selectOptions(screen.getByLabelText("Region"), "North");
    expect(screen.getByText("2 matching orders")).toBeInTheDocument();

    // New live ticks arrive for North and South
    act(() => {
      sockets[0].emitSales([
        { id: "4", region: "North", product: "Edge Monitor", sales: 500 },
        { id: "5", region: "South", product: "Edge Monitor", sales: 900 },
      ]);
      while (pendingFrames.length > 0) {
        pendingFrames.shift()();
      }
    });

    // North revenue grows from $1,000 to $1,500; South tick stays filtered out
    expect(screen.getByText("3 matching orders")).toBeInTheDocument();
    const northBar = screen.getByTestId("bar-North");
    expect(within(northBar).getByText("$1,500")).toBeInTheDocument();
    expect(screen.getByText("Edge Monitor")).toBeInTheDocument();
  });

  it("filters by product query and switches chart metric using a transition", async () => {
    const user = userEvent.setup();

    render(<SalesDashboard initialData={SEED_SALES} />);

    const searchInput = screen.getByLabelText("Product search");
    await user.type(searchInput, "Pipeline");

    expect(searchInput).toHaveValue("Pipeline");
    expect(screen.getByText("1 matching orders")).toBeInTheDocument();
    expect(within(screen.getByTestId("bar-North")).getByText("$400")).toBeInTheDocument();

    await user.click(screen.getByRole("button", { name: "Orders" }));
    expect(screen.getByText("Orders by Region")).toBeInTheDocument();
    expect(within(screen.getByTestId("bar-North")).getByText("1")).toBeInTheDocument();

    await user.click(screen.getByRole("button", { name: "Reset" }));
    expect(screen.getByText("3 matching orders")).toBeInTheDocument();
  });

  it("skips re-rendering memoized chart and table on unrelated urgent state updates", async () => {
    const user = userEvent.setup();
    const onChartRender = vi.fn();
    const onTableRender = vi.fn();

    render(
      <SalesDashboard
        initialData={SEED_SALES}
        onChartRender={onChartRender}
        onTableRender={onTableRender}
      />
    );

    const chartCallsBefore = onChartRender.mock.calls.length;
    const tableCallsBefore = onTableRender.mock.calls.length;

    // Pausing and resuming updates header state, not deferredSales or metric
    await user.click(screen.getByRole("button", { name: "Pause Feed" }));
    await user.click(screen.getByRole("button", { name: "Resume Feed" }));

    expect(onChartRender.mock.calls.length).toBe(chartCallsBefore);
    expect(onTableRender.mock.calls.length).toBe(tableCallsBefore);
  });
});
