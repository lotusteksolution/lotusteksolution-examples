import GettingStarted, { plan } from "./content/getting-started.mdx";

export function App() {
  return (
    <main>
      <p>Plan: {plan.name}</p>
      <GettingStarted />
    </main>
  );
}
