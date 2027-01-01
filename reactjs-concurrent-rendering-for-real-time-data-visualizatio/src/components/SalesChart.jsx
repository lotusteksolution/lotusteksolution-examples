import { memo } from "react";
import { Card } from "react-bootstrap";
import { aggregateByRegion } from "../data/salesStream.js";

const BAR_COLORS = {
  North: "#0f7c86",
  South: "#2f8fdd",
  East: "#f39c34",
  West: "#4caf50",
};

const SalesChart = memo(function SalesChart({ data, metric, onRender }) {
  onRender?.();

  const buckets = aggregateByRegion(data);
  const values = buckets.map((b) => (metric === "orders" ? b.count : b.total));
  const maxValue = Math.max(...values, 1);

  const chartWidth = 640;
  const chartHeight = 260;
  const paddingLeft = 56;
  const paddingBottom = 42;
  const paddingTop = 28;
  const usableHeight = chartHeight - paddingTop - paddingBottom;
  const slotWidth = (chartWidth - paddingLeft - 24) / buckets.length;
  const barWidth = Math.min(72, slotWidth * 0.56);

  return (
    <Card className="shadow-sm border-0 h-100">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-center mb-2">
          <Card.Title as="h2" className="h5 mb-0">
            {metric === "orders" ? "Orders by Region" : "Revenue by Region"}
          </Card.Title>
          <span className="text-muted small">{data.length} matching orders</span>
        </div>

        <svg
          className="chart-svg"
          viewBox={`0 0 ${chartWidth} ${chartHeight}`}
          role="img"
          aria-label={
            metric === "orders"
              ? "Bar chart of order count by region"
              : "Bar chart of sales revenue by region"
          }
        >
          <line
            x1={paddingLeft}
            y1={paddingTop + usableHeight}
            x2={chartWidth - 16}
            y2={paddingTop + usableHeight}
            stroke="#dee2e6"
            strokeWidth="2"
          />

          {buckets.map((bucket, index) => {
            const value = metric === "orders" ? bucket.count : bucket.total;
            const barHeight = Math.round((value / maxValue) * usableHeight);
            const x = paddingLeft + index * slotWidth + (slotWidth - barWidth) / 2;
            const y = paddingTop + usableHeight - barHeight;
            const label =
              metric === "orders" ? `${value}` : `$${value.toLocaleString()}`;

            return (
              <g key={bucket.region} data-testid={`bar-${bucket.region}`}>
                <rect
                  x={x}
                  y={y}
                  width={barWidth}
                  height={Math.max(barHeight, 2)}
                  rx="6"
                  fill={BAR_COLORS[bucket.region]}
                />
                <text
                  x={x + barWidth / 2}
                  y={y - 8}
                  textAnchor="middle"
                  fontSize="13"
                  fontWeight="600"
                  fill="#212529"
                >
                  {label}
                </text>
                <text
                  x={x + barWidth / 2}
                  y={chartHeight - 14}
                  textAnchor="middle"
                  fontSize="14"
                  fill="#495057"
                >
                  {bucket.region}
                </text>
              </g>
            );
          })}
        </svg>
      </Card.Body>
    </Card>
  );
});

export default SalesChart;
