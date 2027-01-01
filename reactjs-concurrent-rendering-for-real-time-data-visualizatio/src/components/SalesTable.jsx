import { memo } from "react";
import { Card, Table } from "react-bootstrap";

const MAX_VISIBLE_ROWS = 50;

const SalesTable = memo(function SalesTable({ data, onRender }) {
  onRender?.();

  const visibleRows = data.slice(0, MAX_VISIBLE_ROWS);

  return (
    <Card className="shadow-sm border-0 h-100">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <Card.Title as="h2" className="h5 mb-0">
            Recent Sales
          </Card.Title>
          <span className="text-muted small">
            Showing {visibleRows.length} of {data.length}
          </span>
        </div>

        <div className="table-responsive">
          <Table striped hover size="sm" className="align-middle mb-0">
            <thead>
              <tr>
                <th>Region</th>
                <th>Product</th>
                <th className="text-end">Sales</th>
              </tr>
            </thead>
            <tbody>
              {visibleRows.length === 0 ? (
                <tr>
                  <td colSpan={3} className="text-center text-muted py-4">
                    No sales match the current filters.
                  </td>
                </tr>
              ) : (
                visibleRows.map((row) => (
                  <tr key={row.id}>
                    <td>{row.region}</td>
                    <td>{row.product}</td>
                    <td className="text-end fw-semibold">
                      ${row.sales.toLocaleString()}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </Table>
        </div>
      </Card.Body>
    </Card>
  );
});

export default SalesTable;
