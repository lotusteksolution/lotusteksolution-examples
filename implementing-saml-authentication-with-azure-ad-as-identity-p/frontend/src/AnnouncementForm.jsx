import { useState } from "react";
import { Alert, Button, Card, Form } from "react-bootstrap";
import { post } from "./api.js";

const messages = {
  201: "Published",
  401: "Your session ended. Sign in again.",
  403: "You are not allowed to publish",
};

export default function AnnouncementForm() {
  const [text, setText] = useState("");
  const [status, setStatus] = useState(null);

  async function publish(event) {
    event.preventDefault();
    const response = await post("/api/announcements", { text });
    setStatus(response.status);
    if (response.ok) setText("");
  }

  return (
    <Card body className="shadow-sm">
      <Form onSubmit={publish}>
        <Form.Group className="mb-3" controlId="announcement">
          <Form.Label>New announcement</Form.Label>
          <Form.Control value={text} onChange={(e) => setText(e.target.value)} required />
        </Form.Group>
        <Button type="submit">Publish</Button>
      </Form>
      {status && (
        <Alert className="mt-3 mb-0" variant={status === 201 ? "success" : "danger"}>
          {messages[status] ?? "Error " + status}
        </Alert>
      )}
    </Card>
  );
}
