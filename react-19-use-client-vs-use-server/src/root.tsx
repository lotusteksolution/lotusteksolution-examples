import 'bootstrap/dist/css/bootstrap.min.css'
import { LeakyPage } from './leaky/leaky-page.tsx'
import { OrdersPage } from './orders/orders-page.tsx'
import { getCurrentUser } from './session.ts'

export async function Root({ url }: { url: URL }) {
  const user = await getCurrentUser()
  const Page = url.pathname === '/leaky' ? LeakyPage : OrdersPage

  return (
    <html lang="en">
      <head>
        <meta charSet="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <title>My orders</title>
      </head>
      <body className="bg-body-tertiary">
        <nav className="navbar navbar-expand navbar-dark bg-primary mb-4">
          <div className="container">
            <a className="navbar-brand" href="/">
              My orders
            </a>
            <div className="navbar-nav">
              <a className="nav-link" href="/">
                Safe page
              </a>
              <a className="nav-link" href="/leaky">
                Leaky page
              </a>
              <a className="nav-link" href="/demo-login?user=ann">
                Sign in as Ann
              </a>
              <a className="nav-link" href="/demo-login?user=bob">
                Sign in as Bob
              </a>
            </div>
          </div>
        </nav>
        <main className="container" style={{ maxWidth: 720 }}>
          {user ? (
            <Page user={user} />
          ) : (
            <p className="alert alert-warning">Pick a user in the menu.</p>
          )}
        </main>
      </body>
    </html>
  )
}
