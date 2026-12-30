import { use } from 'react';
import { loadUser } from './api.js';

// Broken on purpose: every render attempt starts a new request.
export default function UncachedProfile({ id }) {
  const user = use(loadUser(id));
  return <h2>{user.name}</h2>;
}
