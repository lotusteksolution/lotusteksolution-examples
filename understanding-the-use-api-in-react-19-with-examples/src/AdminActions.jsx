import { use } from 'react';
import Button from 'react-bootstrap/Button';
import { CurrentUserContext } from './CurrentUserContext.jsx';

export default function AdminActions({ visible }) {
  if (!visible) return null;

  // Allowed after an early return, unlike useContext.
  const currentUserPromise = use(CurrentUserContext);
  const currentUser = use(currentUserPromise);

  return currentUser.isAdmin ? (
    <Button variant="outline-danger" size="sm">Deactivate account</Button>
  ) : null;
}
