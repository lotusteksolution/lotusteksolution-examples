import { useState } from 'react'
import Button from '../components/Button.jsx'
import FeatureCard from '../components/FeatureCard.jsx'

export default function Home() {
  const [count, setCount] = useState(0)

  return (
    <main id="home" className="mx-auto max-w-5xl px-4 py-16">
      <section className="text-center">
        <h1 className="text-3xl font-bold sm:text-5xl">Welcome to Tailwind + React</h1>
        <p className="mt-4 text-lg">You clicked {count} times.</p>
        <div className="mt-8 flex justify-center gap-4">
          <Button onClick={() => setCount(count + 1)}>Get started</Button>
          <Button variant="secondary" disabled={count === 0} onClick={() => setCount(0)}>
            Reset
          </Button>
        </div>
      </section>

      <section id="features" className="mt-16 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        <FeatureCard title="Responsive">One column on phones, three on laptops.</FeatureCard>
        <FeatureCard title="Themed">Brand colors live in one CSS file.</FeatureCard>
        <FeatureCard title="Dark mode">Follows the operating system setting.</FeatureCard>
      </section>
    </main>
  )
}
