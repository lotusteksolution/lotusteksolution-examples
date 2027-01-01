import { describe, expect, it, vi } from "vitest";
import {
  aggregateByRegion,
  createBufferedSocket,
  filterSales,
  mergeSales,
} from "../data/salesStream.js";

function createFakeSocketClass() {
  const instances = [];

  class FakeWebSocket {
    constructor(url) {
      this.url = url;
      this.closed = false;
      instances.push(this);
    }

    emitOpen() {
      this.onopen?.();
    }

    emitMessage(payload) {
      const data = typeof payload === "string" ? payload : JSON.stringify(payload);
      this.onmessage?.({ data });
    }

    close() {
      this.closed = true;
      this.onclose?.();
    }
  }

  return { FakeWebSocket, instances };
}

describe("salesStream helpers", () => {
  it("coalesces many WebSocket messages into a single animation-frame flush", () => {
    const { FakeWebSocket, instances } = createFakeSocketClass();
    const batches = [];
    const frames = [];

    const cleanup = createBufferedSocket({
      url: "wss://example.test/sales",
      WebSocketImpl: FakeWebSocket,
      scheduleFrame: (cb) => {
        frames.push(cb);
        return frames.length;
      },
      cancelFrame: vi.fn(),
      onBatch: (batch) => batches.push(batch),
    });

    const socket = instances[0];
    for (let i = 1; i <= 50; i += 1) {
      socket.emitMessage({
        id: `m-${i}`,
        region: "North",
        product: "Data Pipeline",
        sales: 100 + i,
      });
    }
    // Malformed payloads are ignored instead of crashing the stream
    socket.emitMessage("{not-valid-json");

    expect(frames).toHaveLength(1);
    expect(batches).toHaveLength(0);

    frames[0]();

    expect(batches).toHaveLength(1);
    expect(batches[0]).toHaveLength(50);

    cleanup();
    expect(socket.closed).toBe(true);
  });

  it("caps the pending buffer and stored history to prevent unbounded growth", () => {
    const { FakeWebSocket, instances } = createFakeSocketClass();
    const batches = [];
    let scheduled = null;

    createBufferedSocket({
      url: "wss://example.test/sales",
      maxBuffer: 3,
      WebSocketImpl: FakeWebSocket,
      scheduleFrame: (cb) => {
        scheduled = cb;
        return 1;
      },
      cancelFrame: vi.fn(),
      onBatch: (batch) => batches.push(batch),
    });

    const socket = instances[0];
    for (let i = 1; i <= 5; i += 1) {
      socket.emitMessage({
        id: `s-${i}`,
        region: "East",
        product: "Edge Monitor",
        sales: i * 10,
      });
    }

    scheduled();
    expect(batches[0].map((item) => item.id)).toEqual(["s-3", "s-4", "s-5"]);

    const merged = mergeSales(
      [{ id: "old-1", region: "West", product: "Query Engine", sales: 50 }],
      batches[0],
      3
    );
    expect(merged.map((item) => item.id)).toEqual(["s-5", "s-4", "s-3"]);
  });

  it("filters and aggregates sales accurately", () => {
    const sample = [
      { id: "1", region: "North", product: "Data Pipeline", sales: 300 },
      { id: "2", region: "North", product: "Cloud Backup", sales: 200 },
      { id: "3", region: "South", product: "Data Pipeline", sales: 450 },
    ];

    const filtered = filterSales(sample, { region: "North", product: "pipeline" });
    expect(filtered).toHaveLength(1);
    expect(filtered[0].id).toBe("1");

    const buckets = aggregateByRegion(sample);
    expect(buckets.find((b) => b.region === "North")).toEqual({
      region: "North",
      total: 500,
      count: 2,
    });
    expect(buckets.find((b) => b.region === "South")).toEqual({
      region: "South",
      total: 450,
      count: 1,
    });
  });
});
