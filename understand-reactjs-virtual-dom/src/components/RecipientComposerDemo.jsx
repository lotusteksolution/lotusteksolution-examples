import { useState } from 'react';
import { Badge, Button, ButtonGroup, Card, Form } from 'react-bootstrap';

const RECIPIENTS = [
  { id: 'u-1', name: 'Taylor' },
  { id: 'u-2', name: 'Maya' },
  { id: 'u-3', name: 'Devon' },
];

function MessageDraft({ recipient }) {
  const [text, setText] = useState('');

  return (
    <Form.Group controlId={`draft-${recipient.id}`}>
      <Form.Label>Message to {recipient.name}</Form.Label>
      <Form.Control
        as="textarea"
        rows={3}
        placeholder={`Write a message to ${recipient.name}...`}
        value={text}
        onChange={(e) => setText(e.target.value)}
      />
    </Form.Group>
  );
}

export default function RecipientComposerDemo({ initialResetWithKey = true }) {
  const [selectedId, setSelectedId] = useState(RECIPIENTS[0].id);
  const [resetWithKey, setResetWithKey] = useState(initialResetWithKey);

  const selected = RECIPIENTS.find((r) => r.id === selectedId);

  return (
    <Card className="shadow-sm h-100">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <strong>3. Same Position vs Reset Key</strong>
        <Badge bg={resetWithKey ? 'success' : 'warning'} text={resetWithKey ? undefined : 'dark'}>
          {resetWithKey ? 'key={selected.id}' : 'No key'}
        </Badge>
      </Card.Header>
      <Card.Body>
        <div className="d-flex flex-wrap justify-content-between gap-2 mb-3">
          <ButtonGroup size="sm">
            {RECIPIENTS.map((person) => (
              <Button
                key={person.id}
                variant={person.id === selectedId ? 'primary' : 'outline-primary'}
                onClick={() => setSelectedId(person.id)}
              >
                {person.name}
              </Button>
            ))}
          </ButtonGroup>

          <Button
            size="sm"
            variant="outline-secondary"
            onClick={() => setResetWithKey((v) => !v)}
          >
            {resetWithKey ? 'Remove key' : 'Add key={selected.id}'}
          </Button>
        </div>

        {resetWithKey ? (
          <MessageDraft key={selected.id} recipient={selected} />
        ) : (
          <MessageDraft recipient={selected} />
        )}
      </Card.Body>
    </Card>
  );
}
