import { Suspense, useState, useTransition } from 'react';
import { ErrorBoundary } from 'react-error-boundary';
import Alert from 'react-bootstrap/Alert';
import Button from 'react-bootstrap/Button';
import ButtonGroup from 'react-bootstrap/ButtonGroup';
import Form from 'react-bootstrap/Form';
import Spinner from 'react-bootstrap/Spinner';
import UserProfile from './UserProfile.jsx';
import { getUser, refreshUser } from './userCache.js';

const people = [
  { id: 1, label: 'Ada' },
  { id: 2, label: 'Ben' },
  { id: 3, label: 'Chloe' },
  { id: 99, label: 'Missing user' },
];

export default function UserPanel() {
  const [userId, setUserId] = useState(1);
  const [userPromise, setUserPromise] = useState(() => getUser(1));
  const [showActions, setShowActions] = useState(false);
  const [isPending, startTransition] = useTransition();

  function selectUser(id) {
    setUserId(id);
    setUserPromise(getUser(id));
  }

  function reloadUser() {
    startTransition(() => {
      setUserPromise(refreshUser(userId));
    });
  }

  return (
    <>
      <div className="d-flex flex-wrap gap-3 align-items-center mb-3">
        <ButtonGroup aria-label="Choose a user">
          {people.map(({ id, label }) => (
            <Button
              key={id}
              variant={id === userId ? 'primary' : 'outline-primary'}
              onClick={() => selectUser(id)}
            >
              {label}
            </Button>
          ))}
        </ButtonGroup>
        <Button variant="secondary" onClick={reloadUser} disabled={isPending}>
          {isPending ? 'Refreshing...' : 'Refresh'}
        </Button>
        <Form.Check
          type="switch"
          id="show-actions"
          label="Admin actions"
          checked={showActions}
          onChange={(e) => startTransition(() => setShowActions(e.target.checked))}
        />
      </div>

      <ErrorBoundary
        resetKeys={[userPromise]}
        fallbackRender={({ error }) => (
          <Alert variant="danger">
            <p>Could not load this user: {error.message}</p>
            <Button variant="danger" onClick={reloadUser}>Try again</Button>
          </Alert>
        )}
      >
        <Suspense key={userId} fallback={<Loading />}>
          <UserProfile userPromise={userPromise} showActions={showActions} />
        </Suspense>
      </ErrorBoundary>
    </>
  );
}

function Loading() {
  return (
    <p role="status">
      <Spinner size="sm" aria-hidden="true" /> Loading user...
    </p>
  );
}
