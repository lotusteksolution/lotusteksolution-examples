import { useState } from 'react';
import { Badge, Button, Card, Form } from 'react-bootstrap';

function StableField() {
  const [value, setValue] = useState('');

  return (
    <Form.Group controlId="stable-field">
      <Form.Label>Draft title (top-level component)</Form.Label>
      <Form.Control
        type="text"
        placeholder="Type here, then re-render parent"
        value={value}
        onChange={(e) => setValue(e.target.value)}
      />
    </Form.Group>
  );
}

export default function NestedComponentDemo({ initialBrokenMode = false }) {
  const [parentTicks, setParentTicks] = useState(0);
  const [brokenMode, setBrokenMode] = useState(initialBrokenMode);

  // Anti-pattern: defining a component inside render creates a new function
  // reference every time, forcing React to unmount and recreate the DOM node.
  function InlineField() {
    const [value, setValue] = useState('');

    return (
      <Form.Group controlId="inline-field">
        <Form.Label>Draft title (nested component)</Form.Label>
        <Form.Control
          type="text"
          placeholder="Type here, then re-render parent"
          value={value}
          onChange={(e) => setValue(e.target.value)}
        />
      </Form.Group>
    );
  }

  return (
    <Card className="shadow-sm h-100">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <strong>4. Component Defined Inside Render</strong>
        <Badge bg={brokenMode ? 'danger' : 'success'}>
          {brokenMode ? 'Inline (Broken)' : 'Top-Level (Fixed)'}
        </Badge>
      </Card.Header>
      <Card.Body>
        <div className="d-flex flex-wrap gap-2 mb-3">
          <Button
            size="sm"
            variant="primary"
            onClick={() => setParentTicks((t) => t + 1)}
          >
            Re-render Parent ({parentTicks})
          </Button>
          <Button
            size="sm"
            variant="outline-secondary"
            onClick={() => setBrokenMode((v) => !v)}
          >
            Switch to {brokenMode ? 'Top-Level' : 'Inline'}
          </Button>
        </div>

        {brokenMode ? <InlineField /> : <StableField />}
      </Card.Body>
    </Card>
  );
}
