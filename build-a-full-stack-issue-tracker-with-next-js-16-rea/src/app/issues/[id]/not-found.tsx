import Link from "next/link";

export default function IssueNotFound() {
  return (
    <div className="card shadow-sm border-0">
      <div className="card-body p-4 text-center">
        <span className="badge text-bg-secondary mb-2">404</span>
        <h1 className="h4 fw-bold mb-2">Issue not found</h1>
        <p className="text-muted mb-3">
          This issue may have been deleted or the URL ID is invalid.
        </p>
        <Link href="/" className="btn btn-primary">
          Back to issue board
        </Link>
      </div>
    </div>
  );
}
