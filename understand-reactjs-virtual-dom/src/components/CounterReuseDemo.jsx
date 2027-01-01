import { useEffect, useRef, useState } from 'react';
import { Badge, Button, Card, Form } from 'react-bootstrap';

export default function CounterReuseDemo() {
  const [count, setCount] = useState(0);
  const [domStats, setDomStats] = useState({ textPatches: 0, nodesReplaced: 0 });
  const observedRef = useRef(null);

  useEffect(() => {
    const target = observedRef.current;
    if (!target || typeof MutationObserver === 'undefined') return;

    const observer = new MutationObserver((records) => {
      let textPatches = 0;
      let nodesReplaced = 0;
      for (const record of records) {
        if (record.type === 'characterData') textPatches += 1;
        if (record.type === 'childList') {
          nodesReplaced += record.addedNodes.length + record.removedNodes.length;
        }
      }
      if (textPatches > 0 || nodesReplaced > 0) {
        setDomStats((prev) => ({
          textPatches: prev.textPatches + textPatches,
          nodesReplaced: prev.nodesReplaced + nodesReplaced,
        }));
      }
    });

    observer.observe(target, {
      subtree: true,
      characterData: true,
      childList: true,
    });
    return () => observer.disconnect();
  }, []);

  return (
    <Card className="shadow-sm h-100">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <strong>1. Minimal DOM Patching</strong>
        <Badge bg="success">DOM Node Reused</Badge>
      </Card.Header>
      <Card.Body>
        <div ref={observedRef}>
          <h2 className="h4 mb-3">Count: {count}</h2>
          <Form.Group className="mb-3" controlId="sibling-note">
            <Form.Label>Uncontrolled note (stays untouched on re-render)</Form.Label>
            <Form.Control
              type="text"
              placeholder="Type here, then click Increment"
            />
          </Form.Group>
        </div>

        <Button variant="primary" onClick={() => setCount((c) => c + 1)}>
          Increment
        </Button>

        <div className="mt-3 small text-muted">
          DOM mutations observed: <strong>{domStats.textPatches}</strong> text
          patches, <strong>{domStats.nodesReplaced}</strong> nodes replaced.
        </div>
      </Card.Body>
    </Card>
  );
}
