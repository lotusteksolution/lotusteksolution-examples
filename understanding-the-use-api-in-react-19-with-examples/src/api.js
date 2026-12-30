const users = {
  1: { id: 1, name: 'Ada', role: 'Backend developer', city: 'Hanoi' },
  2: { id: 2, name: 'Ben', role: 'Frontend developer', city: 'Lisbon' },
  3: { id: 3, name: 'Chloe', role: 'Designer', city: 'Montreal' },
};

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

// Stands in for a real call such as:
//   const res = await fetch(`/api/users/${id}`);
//   if (!res.ok) throw new Error(`HTTP ${res.status}`);
//   return res.json();
export async function loadUser(id) {
  await wait(800);
  if (!users[id]) throw new Error(`User ${id} not found`);
  return { ...users[id], loadedAt: new Date().toLocaleTimeString() };
}

export async function loadCurrentUser() {
  await wait(300);
  return { name: 'Ada', isAdmin: true };
}
