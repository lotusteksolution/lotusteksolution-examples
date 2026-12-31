// Page and Sidebar never use `user`. They only carry it.
export function DrilledPage({ user }) {
  return (
    <main>
      <DrilledSidebar user={user} />
    </main>
  );
}

function DrilledSidebar({ user }) {
  return (
    <aside>
      <UserMenu user={user} />
    </aside>
  );
}

export function UserMenu({ user }) {
  return <p>Signed in as {user.name}</p>;
}
