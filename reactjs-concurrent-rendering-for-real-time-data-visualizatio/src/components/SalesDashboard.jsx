import { useDeferredValue, useMemo, useState, useTransition } from "react";
import { Badge, Button, ButtonGroup, Col, Container, Navbar, Row } from "react-bootstrap";
import { filterSales } from "../data/salesStream.js";
import { useSalesStream } from "../hooks/useSalesStream.js";
import FilterControls from "./FilterControls.jsx";
import SalesChart from "./SalesChart.jsx";
import SalesTable from "./SalesTable.jsx";

export default function SalesDashboard({
  url = "",
  simulate = false,
  initialData,
  WebSocketImpl,
  onChartRender,
  onTableRender,
}) {
  const { salesData, status, paused, togglePause } = useSalesStream({
    url,
    simulate,
    initialData,
    WebSocketImpl,
  });

  // Urgent UI state: filter inputs respond immediately on every keystroke
  const [filters, setFilters] = useState({ region: "", product: "" });
  const [metric, setMetric] = useState("revenue");
  const [isPending, startTransition] = useTransition();

  // Deferred values: heavy chart and table lag behind rapid typing or ticks
  const deferredSales = useDeferredValue(salesData, []);
  const deferredRegion = useDeferredValue(filters.region);
  const deferredProduct = useDeferredValue(filters.product);

  // Derived data: never duplicated in useState, so live ticks always match filters
  const filteredSales = useMemo(
    () =>
      filterSales(deferredSales, {
        region: deferredRegion,
        product: deferredProduct,
      }),
    [deferredSales, deferredRegion, deferredProduct]
  );

  const isStale =
    isPending ||
    deferredSales !== salesData ||
    deferredRegion !== filters.region ||
    deferredProduct !== filters.product;

  const handleMetricChange = (nextMetric) => {
    startTransition(() => {
      setMetric(nextMetric);
    });
  };

  const handleReset = () => {
    setFilters({ region: "", product: "" });
  };

  const statusBadgeVariant =
    status === "live" ? "success" : status === "paused" ? "warning" : "secondary";

  return (
    <>
      <Navbar bg="dark" variant="dark" className="mb-4">
        <Container>
          <Navbar.Brand>Real-Time Sales Dashboard</Navbar.Brand>
          <div className="d-flex align-items-center gap-3">
            <Badge bg={statusBadgeVariant} className="text-uppercase">
              {status}
            </Badge>
            <ButtonGroup size="sm" aria-label="Chart metric">
              <Button
                variant={metric === "revenue" ? "light" : "outline-light"}
                onClick={() => handleMetricChange("revenue")}
              >
                Revenue
              </Button>
              <Button
                variant={metric === "orders" ? "light" : "outline-light"}
                onClick={() => handleMetricChange("orders")}
              >
                Orders
              </Button>
            </ButtonGroup>
          </div>
        </Container>
      </Navbar>

      <Container className="pb-5">
        <FilterControls
          filters={filters}
          onRegionChange={(region) => setFilters((prev) => ({ ...prev, region }))}
          onProductChange={(product) => setFilters((prev) => ({ ...prev, product }))}
          onReset={handleReset}
          paused={paused}
          onTogglePause={togglePause}
          isUpdating={isStale}
        />

        <Row className={`g-4 dashboard-panel ${isStale ? "is-stale" : ""}`}>
          <Col lg={7}>
            <SalesChart
              data={filteredSales}
              metric={metric}
              onRender={onChartRender}
            />
          </Col>
          <Col lg={5}>
            <SalesTable data={filteredSales} onRender={onTableRender} />
          </Col>
        </Row>
      </Container>
    </>
  );
}
