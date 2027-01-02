"use client";

import Link from "next/link";
import { useEffect } from "react";
import Button from "react-bootstrap/Button";

interface IssueErrorProps {
  error: Error & { digest?: string };
  reset: () => void;
}

export default function IssueDetailError({ error, reset }: IssueErrorProps) {
  useEffect(() => {
    console.error("Issue detail error:", error);
  }, [error]);

  return (
    <div className="card shadow-sm border-0">
      <div className="card-body p-4 text-center">
        <span className="badge text-bg-danger mb-2">Load Failed</span>
        <h1 className="h4 fw-bold mb-2">Could not load this issue</h1>
        <p className="text-muted mb-3">
          {error.message || "A database or network error prevented loading this issue."}
        </p>
        <div className="d-flex justify-content-center gap-2">
          <Button type="button" variant="primary" onClick={() => reset()}>
            Retry loading issue
          </Button>
          <Link href="/" className="btn btn-outline-secondary">
            Back to board
          </Link>
        </div>
      </div>
    </div>
  );
}
