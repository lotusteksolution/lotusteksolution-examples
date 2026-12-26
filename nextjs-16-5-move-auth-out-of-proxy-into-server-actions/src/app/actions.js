'use server';

import { verifySession } from '../lib/dal.js';
import { db } from '../lib/db.js';

export async function deleteProject(prevState, formData) {
  // 1. Authentication: who is calling? Checked here, not in Proxy.
  const session = await verifySession();
  if (!session) {
    return { ok: false, error: 'Please sign in again.' };
  }

  // 2. Validate input: formData comes straight from the network.
  const projectId = formData.get('projectId');
  if (typeof projectId !== 'string' || projectId.length === 0) {
    return { ok: false, error: 'Missing project id.' };
  }

  // 3. Authorization: may this user touch this record?
  const project = await db.projects.findById(projectId);
  if (!project) {
    return { ok: false, error: 'Project not found.' };
  }
  const isOwner = project.ownerId === session.userId;
  if (!isOwner && session.role !== 'admin') {
    return { ok: false, error: 'You cannot delete this project.' };
  }

  // 4. Only now do the mutation.
  await db.projects.delete(projectId);
  return { ok: true, error: null };
}
