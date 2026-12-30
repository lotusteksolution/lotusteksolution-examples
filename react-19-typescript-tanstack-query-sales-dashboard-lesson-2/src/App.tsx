import { Card } from './components/Card'
import { Layout } from './components/Layout'

export default function App() {
  return (
    <Layout>
      <Card id="overview" title="Overview">
        <p className="text-muted">Stat cards will go here.</p>
      </Card>
      <Card id="charts" title="Charts">
        <p className="text-muted">Charts will go here.</p>
      </Card>
      <Card id="orders" title="Orders">
        <p className="text-muted">The orders table will go here.</p>
      </Card>
    </Layout>
  )
}
