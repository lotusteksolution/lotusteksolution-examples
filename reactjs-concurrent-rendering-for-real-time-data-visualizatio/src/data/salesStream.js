export const REGIONS = ["North", "South", "East", "West"];

export const PRODUCTS = [
  "Analytics Suite",
  "Cloud Backup",
  "Data Pipeline",
  "Edge Monitor",
  "Query Engine",
];

export const MAX_SALES_RECORDS = 1000;

export function mergeSales(previous, incoming, maxRecords = MAX_SALES_RECORDS) {
  if (!incoming || incoming.length === 0) {
    return previous;
  }
  const newestFirst = [...incoming].reverse();
  return [...newestFirst, ...previous].slice(0, maxRecords);
}

export function filterSales(sales, filters) {
  const region = filters.region || "";
  const productQuery = (filters.product || "").trim().toLowerCase();

  if (!region && !productQuery) {
    return sales;
  }

  return sales.filter((sale) => {
    if (region && sale.region !== region) {
      return false;
    }
    if (productQuery && !sale.product.toLowerCase().includes(productQuery)) {
      return false;
    }
    return true;
  });
}

export function aggregateByRegion(sales) {
  const totals = new Map(
    REGIONS.map((region) => [region, { region, total: 0, count: 0 }])
  );

  for (const sale of sales) {
    const bucket = totals.get(sale.region);
    if (bucket) {
      bucket.total += sale.sales;
      bucket.count += 1;
    }
  }

  return Array.from(totals.values());
}

export function parseSalesPayload(raw) {
  try {
    const parsed = typeof raw === "string" ? JSON.parse(raw) : raw;
    const items = Array.isArray(parsed) ? parsed : [parsed];
    return items.filter(
      (item) =>
        item &&
        typeof item.id !== "undefined" &&
        typeof item.region === "string" &&
        typeof item.product === "string" &&
        typeof item.sales === "number" &&
        Number.isFinite(item.sales)
    );
  } catch {
    return [];
  }
}

export function createBufferedSocket({
  url,
  onBatch,
  onStatus,
  maxBuffer = 500,
  WebSocketImpl = globalThis.WebSocket,
  scheduleFrame = (cb) => globalThis.requestAnimationFrame(cb),
  cancelFrame = (id) => globalThis.cancelAnimationFrame(id),
}) {
  const socket = new WebSocketImpl(url);
  let buffer = [];
  let frameId = null;
  let closed = false;

  const flush = () => {
    frameId = null;
    if (closed || buffer.length === 0) {
      return;
    }
    const batch = buffer;
    buffer = [];
    onBatch(batch);
  };

  socket.onopen = () => {
    if (!closed) {
      onStatus?.("live");
    }
  };

  socket.onmessage = (event) => {
    if (closed) {
      return;
    }
    const valid = parseSalesPayload(event.data);
    if (valid.length === 0) {
      return;
    }
    buffer.push(...valid);
    if (buffer.length > maxBuffer) {
      buffer = buffer.slice(-maxBuffer);
    }
    if (frameId === null) {
      frameId = scheduleFrame(flush);
    }
  };

  socket.onerror = () => {
    if (!closed) {
      onStatus?.("error");
    }
  };

  socket.onclose = () => {
    if (!closed) {
      onStatus?.("closed");
    }
  };

  return () => {
    closed = true;
    buffer = [];
    if (frameId !== null) {
      cancelFrame(frameId);
      frameId = null;
    }
    socket.close();
  };
}

export function createSaleEvent(id, timestamp = Date.now()) {
  const region = REGIONS[id % REGIONS.length];
  const product = PRODUCTS[(id * 3) % PRODUCTS.length];
  const sales = 120 + ((id * 73) % 880);
  return {
    id: `sale-${id}`,
    region,
    product,
    sales,
    timestamp,
  };
}

export function createInitialSales(count = 40) {
  const now = Date.now();
  const rows = [];
  for (let i = count; i >= 1; i -= 1) {
    rows.push(createSaleEvent(i, now - (count - i) * 1000));
  }
  return rows;
}
