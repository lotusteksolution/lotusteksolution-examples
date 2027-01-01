import { useEffect, useState } from "react";
import { Badge, Button, Card, Container, Form, Navbar, Table } from "react-bootstrap";
import { api, logout } from "./api";
import { useUser } from "./AuthGate";

export function OrdersPage() {
  const user = useUser();
  const isAdmin = user.roles.includes("ADMIN");
  const [orders, setOrders] = useState([]);
  const [product, setProduct] = useState("");
  const [total, setTotal] = useState("");
  const [scope, setScope] = useState("mine");

  useEffect(() => {
    let ignore = false;
    const path = scope === "all" ? "/api/orders/all" : "/api/orders";
    api(path)
      .then((res) => res.json())
      .then((data) => {
        if (!ignore) setOrders(data);
      })
      .catch(() => {});
    return () => {
      ignore = true;
    };
  }, [scope]);

  async function handleCreate(event) {
    event.preventDefault();
    const res = await api("/api/orders", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ product, total: Number(total) }),
    });
    const created = await res.json();
    setOrders((prev) => [...prev, created]);
    setProduct("");
    setTotal("");
  }

  return (
    <>
      <Navbar bg="dark" variant="dark" className="mb-4">
        <Container>
          <Navbar.Brand>Shop Orders</Navbar.Brand>
          <div className="d-flex align-items-center gap-3">
            <span className="text-light">
              {user.name}{" "}
              {user.roles.map((role) => (
                <Badge key={role} bg="secondary" className="ms-1">
                  {role}
                </Badge>
              ))}
            </span>
            <Button variant="outline-light" size="sm" onClick={logout}>
              Log out
            </Button>
          </div>
        </Container>
      </Navbar>

      <Container style={{ maxWidth: 760 }}>
        <Card className="mb-4 shadow-sm">
          <Card.Body>
            <Card.Title>New order</Card.Title>
            <Form onSubmit={handleCreate} className="row g-2 align-items-end">
              <Form.Group className="col-md-6">
                <Form.Label>Product</Form.Label>
                <Form.Control
                  value={product}
                  onChange={(e) => setProduct(e.target.value)}
                  placeholder="Mechanical Keyboard"
                  required
                />
              </Form.Group>
              <Form.Group className="col-md-3">
                <Form.Label>Total ($)</Form.Label>
                <Form.Control
                  type="number"
                  step="0.01"
                  value={total}
                  onChange={(e) => setTotal(e.target.value)}
                  placeholder="129.00"
                  required
                />
              </Form.Group>
              <div className="col-md-3 d-grid">
                <Button type="submit" variant="primary">
                  Place order
                </Button>
              </div>
            </Form>
          </Card.Body>
        </Card>

        <Card className="shadow-sm">
          <Card.Body>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <Card.Title className="mb-0">
                {scope === "all" ? "All customer orders" : "Your orders"}
              </Card.Title>
              {isAdmin && (
                <Button
                  size="sm"
                  variant="outline-primary"
                  onClick={() => setScope(scope === "all" ? "mine" : "all")}
                >
                  {scope === "all" ? "Show my orders" : "Show all orders"}
                </Button>
              )}
            </div>
            <Table striped hover responsive className="mb-0">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Product</th>
                  <th className="text-end">Total</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => (
                  <tr key={order.id}>
                    <td>{order.id}</td>
                    <td>{order.product}</td>
                    <td className="text-end">${Number(order.total).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </Table>
          </Card.Body>
        </Card>
      </Container>
    </>
  );
}
