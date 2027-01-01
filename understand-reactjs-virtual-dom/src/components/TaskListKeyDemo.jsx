import { useState } from 'react';
import { Badge, Button, Card, Form, ListGroup } from 'react-bootstrap';

const INITIAL_TASKS = [
  { id: 't-101', title: 'Fix login timeout' },
  { id: 't-102', title: 'Upgrade Vite config' },
];

function TaskRow({ task }) {
  const [note, setNote] = useState('');

  return (
    <ListGroup.Item className="d-flex flex-column gap-2">
      <div className="fw-semibold">{task.title}</div>
      <Form.Control
        size="sm"
        aria-label={`Note for ${task.title}`}
        placeholder="Add a local note..."
        value={note}
        onChange={(e) => setNote(e.target.value)}
      />
    </ListGroup.Item>
  );
}

export default function TaskListKeyDemo({ initialUseStableKeys = true }) {
  const [tasks, setTasks] = useState(INITIAL_TASKS);
  const [useStableKeys, setUseStableKeys] = useState(initialUseStableKeys);
  const [nextId, setNextId] = useState(103);

  function prependUrgentTask() {
    const urgent = {
      id: `t-${nextId}`,
      title: `Urgent hotfix #${nextId}`,
    };
    setNextId((id) => id + 1);
    setTasks((prev) => [urgent, ...prev]);
  }

  function resetList() {
    setTasks(INITIAL_TASKS);
    setNextId(103);
  }

  return (
    <Card className="shadow-sm h-100">
      <Card.Header className="d-flex justify-content-between align-items-center">
        <strong>2. List Keys: Index vs Stable ID</strong>
        <Badge bg={useStableKeys ? 'success' : 'danger'}>
          {useStableKeys ? 'key={task.id}' : 'key={index}'}
        </Badge>
      </Card.Header>
      <Card.Body>
        <div className="d-flex flex-wrap gap-2 mb-3">
          <Button size="sm" variant="primary" onClick={prependUrgentTask}>
            Prepend Urgent Task
          </Button>
          <Button
            size="sm"
            variant="outline-secondary"
            onClick={() => setUseStableKeys((v) => !v)}
          >
            Switch to {useStableKeys ? 'key={index}' : 'key={task.id}'}
          </Button>
          <Button size="sm" variant="outline-danger" onClick={resetList}>
            Reset
          </Button>
        </div>

        <ListGroup>
          {tasks.map((task, index) => (
            <TaskRow
              key={useStableKeys ? task.id : index}
              task={task}
            />
          ))}
        </ListGroup>
      </Card.Body>
    </Card>
  );
}
