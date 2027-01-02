import Link from "next/link";
import { PriorityBadge, StatusBadge } from "@/components/IssueBadges";
import type { Issue } from "@/db/schema";

interface IssueBoardProps {
  issues: Issue[];
  hasFilters: boolean;
}

export function IssueBoard({ issues, hasFilters }: IssueBoardProps) {
  return (
    <div className="card shadow-sm border-0">
      <div className="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <h2 className="h5 mb-0 fw-semibold">Issue Board</h2>
        <span className="small text-muted">
          Showing {issues.length} {issues.length === 1 ? "issue" : "issues"}
        </span>
      </div>

      {issues.length === 0 ? (
        <div className="card-body text-center py-5">
          <p className="fw-semibold mb-1">No issues match the current filters.</p>
          <p className="text-muted small mb-3">
            Try clearing a status, priority, or search term to see more work.
          </p>
          {hasFilters ? (
            <Link href="/" className="btn btn-sm btn-outline-primary">
              Reset filters
            </Link>
          ) : null}
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th scope="col">Issue</th>
                <th scope="col">Status</th>
                <th scope="col">Priority</th>
                <th scope="col">Assignee</th>
                <th scope="col" className="text-end">
                  Details
                </th>
              </tr>
            </thead>
            <tbody>
              {issues.map((issue) => (
                <tr key={issue.id} className="issue-row">
                  <td>
                    <Link
                      href={`/issues/${issue.id}`}
                      className="fw-semibold text-decoration-none text-dark d-block"
                    >
                      #{issue.id} {issue.title}
                    </Link>
                    <div
                      className="small text-muted text-truncate"
                      style={{ maxWidth: 480 }}
                    >
                      {issue.description}
                    </div>
                  </td>
                  <td>
                    <StatusBadge status={issue.status} />
                  </td>
                  <td>
                    <PriorityBadge priority={issue.priority} />
                  </td>
                  <td className="text-muted small">{issue.assignee}</td>
                  <td className="text-end">
                    <Link
                      href={`/issues/${issue.id}`}
                      className="btn btn-sm btn-outline-secondary"
                    >
                      Open
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
