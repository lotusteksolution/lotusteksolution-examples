import { startTransition, useEffect, useRef, useState } from "react";
import {
  MAX_SALES_RECORDS,
  createBufferedSocket,
  createInitialSales,
  createSaleEvent,
  mergeSales,
} from "../data/salesStream.js";

export function useSalesStream({
  url = "",
  simulate = false,
  initialData,
  maxRecords = MAX_SALES_RECORDS,
  WebSocketImpl,
  tickMs = 250,
} = {}) {
  const [salesData, setSalesData] = useState(
    () => initialData ?? (simulate ? createInitialSales(40) : [])
  );
  const [paused, setPaused] = useState(false);
  const [status, setStatus] = useState(url ? "connecting" : simulate ? "live" : "idle");
  const pausedRef = useRef(paused);
  const nextIdRef = useRef((initialData?.length ?? 40) + 1);

  useEffect(() => {
    pausedRef.current = paused;
  }, [paused]);

  useEffect(() => {
    if (url) {
      setStatus("connecting");
      return createBufferedSocket({
        url,
        WebSocketImpl,
        onStatus: setStatus,
        onBatch: (batch) => {
          if (pausedRef.current) {
            return;
          }
          // Non-urgent: live ticks must not block user typing or clicks
          startTransition(() => {
            setSalesData((prev) => mergeSales(prev, batch, maxRecords));
          });
        },
      });
    }

    if (!simulate) {
      return undefined;
    }

    setStatus("live");
    const timer = setInterval(() => {
      if (pausedRef.current) {
        return;
      }
      const batch = [];
      for (let i = 0; i < 4; i += 1) {
        batch.push(createSaleEvent(nextIdRef.current));
        nextIdRef.current += 1;
      }
      startTransition(() => {
        setSalesData((prev) => mergeSales(prev, batch, maxRecords));
      });
    }, tickMs);

    return () => clearInterval(timer);
  }, [url, simulate, maxRecords, WebSocketImpl, tickMs]);

  return {
    salesData,
    status: paused ? "paused" : status,
    paused,
    togglePause: () => setPaused((prev) => !prev),
  };
}
