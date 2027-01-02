"use client";

import Link from "next/link";
import { useEffect } from "react";
import Button from "react-bootstrap/Button";

interface ErrorBoundaryProps {
  error: Error & { digest?: string };
  reset: () => void;
}

export default function GlobalError({ error, reset }: ErrorBoundaryProps) {
  useEffect(() => {
    console.error("Issue board error:", error);
  }, [error]);

  return (
    <div className="card shadow-sm border-0">
      <div className="card-body p-4 text-center">
        <span className="badge text-bg-danger mb-2">Something went wrong</span>
        <h1 className="h4 fw-bold mb-2">We could not load the issue board</h1>
        <p className="text-muted mb-3">
          {error.message || "An unexpected server error occurred while loading issues."}
        </p>
        {error.digest ? (
          <p className="small text-muted mb-3">Error reference: {error.digest}</p>
        ) : null}
        <div className="d-flex justify-content-center gap-2">
          <Button type="button" variant="primary" onClick={() => reset()}>
            Try again
          </Button>
          <Link href="/" className="btn btn-outline-secondary">
            Return home
          </Link>
        </div>
      </div>
    </div>
  );
}
