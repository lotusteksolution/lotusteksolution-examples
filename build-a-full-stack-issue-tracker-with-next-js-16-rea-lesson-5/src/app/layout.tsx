import type { Metadata } from "next";
import Link from "next/link";
import "bootstrap/dist/css/bootstrap.min.css";
import "./globals.css";

export const metadata: Metadata = {
  title: "PulseTrack — Team Issue Tracker",
  description:
    "A fast, filterable team issue tracker built with Next.js 16, React 19, TypeScript, and Drizzle ORM.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="bg-body-tertiary min-vh-100 d-flex flex-column">
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark border-bottom border-secondary-subtle">
          <div className="container">
            <Link className="navbar-brand fw-bold d-flex align-items-center gap-2" href="/">
              <span className="brand-dot" aria-hidden="true" />
              PulseTrack
            </Link>
            <span className="navbar-text small text-light opacity-75 d-none d-sm-inline">
              Next.js 16 + Drizzle ORM
            </span>
          </div>
        </nav>

        <main className="container py-4 flex-grow-1">{children}</main>

        <footer className="border-top bg-white py-3 mt-auto">
          <div className="container d-flex justify-content-between align-items-center small text-muted">
            <span>PulseTrack Issue Tracker</span>
            <span>Built with Next.js 16, React 19 &amp; PostgreSQL</span>
          </div>
        </footer>
      </body>
    </html>
  );
}
