import { UserMenu } from './PropDrilling.jsx';

export function ComposedPage({ user }) {
  return (
    <Page>
      <Sidebar>
        <UserMenu user={user} />
      </Sidebar>
    </Page>
  );
}

function Page({ children }) {
  return <main>{children}</main>;
}

function Sidebar({ children }) {
  return <aside>{children}</aside>;
}
