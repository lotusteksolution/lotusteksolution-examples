import "bootstrap/dist/css/bootstrap.min.css";
import type { Metadata } from "next";
import type { ReactNode } from "react";

export const metadata: Metadata = { title: "Desk Shop" };

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body className="bg-body-tertiary">
        <nav className="navbar navbar-expand bg-dark" data-bs-theme="dark">
          <div className="container">
            <span className="navbar-brand">Desk Shop</span>
            <div className="navbar-nav">
              <a className="nav-link" href="/before">Before</a>
              <a className="nav-link" href="/">After</a>
            </div>
          </div>
        </nav>
        <main className="container py-4">{children}</main>
      </body>
    </html>
  );
}
