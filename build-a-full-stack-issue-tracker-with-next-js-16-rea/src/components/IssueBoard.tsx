"use client";

import Link from "next/link";
import { useOptimistic, useState, useTransition } from "react";
import Alert from "react-bootstrap/Alert";
import Form from "react-bootstrap/Form";
import { updateIssueStatusAction } from "@/app/actions";
import {
  PriorityBadge,
  STATUS_LABELS,
  StatusBadge,
} from "@/components/IssueBadges";
import { ISSUE_STATUSES, type Issue, type IssueStatus } from "@/db/schema";
import { applyOptimisticStatus } from "@/lib/optimistic";

interface IssueBoardProps {
  issues: Issue[];
  hasFilters: boolean;
}

export function IssueBoard({ issues, hasFilters }: IssueBoardProps) {
  const [optimisticIssues, addOptimisticStatus] = useOptimistic(
    issues,
    applyOptimisticStatus,
  );
  const [isPending, startTransition] = useTransition();
  const [pendingId, setPendingId] = useState<number | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  function handleStatusChange(issueId: number, nextStatus: IssueStatus) {
    setErrorMessage(null);
    setPendingId(issueId);

    startTransition(async () => {
      addOptimisticStatus({ id: issueId, status: nextStatus });
      const result = await updateIssueStatusAction(issueId, nextStatus);
      if (!result.ok) {
        setErrorMessage(result.message ?? "Could not update issue status.");
      }
      setPendingId(null);
    });
  }

  return (
    <div className="card shadow-sm border-0">
      <div className="card-header bg-white py-3 d-flex justify-content-between align-items-center">
        <div className="d-flex align-items-center gap-2">
          <h2 className="h5 mb-0 fw-semibold">Issue Board</h2>
          {isPending ? (
            <span className="badge text-bg-light border text-muted">
              Syncing...
            </span>
          ) : null}
        </div>
        <span className="small text-muted">
          Showing {optimisticIssues.length}{" "}
          {optimisticIssues.length === 1 ? "issue" : "issues"}
        </span>
      </div>

      {errorMessage ? (
        <div className="px-3 pt-3">
          <Alert
            variant="danger"
            dismissible
            onClose={() => setErrorMessage(null)}
            className="mb-0 py-2 small"
          >
            {errorMessage} The row status was rolled back to match the server.
          </Alert>
        </div>
      ) : null}

      {optimisticIssues.length === 0 ? (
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
                <th scope="col">Quick Update</th>
                <th scope="col">Priority</th>
                <th scope="col">Assignee</th>
                <th scope="col" className="text-end">
                  Details
                </th>
              </tr>
            </thead>
            <tbody>
              {optimisticIssues.map((issue) => (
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
                      style={{ maxWidth: 420 }}
                    >
                      {issue.description}
                    </div>
                  </td>
                  <td>
                    <StatusBadge status={issue.status} />
                  </td>
                  <td style={{ minWidth: 150 }}>
                    <Form.Select
                      size="sm"
                      aria-label={`Change status for issue ${issue.id}`}
                      value={issue.status}
                      disabled={isPending && pendingId === issue.id}
                      onChange={(event) =>
                        handleStatusChange(
                          issue.id,
                          event.target.value as IssueStatus,
                        )
                      }
                    >
                      {ISSUE_STATUSES.map((status) => (
                        <option key={status} value={status}>
                          {STATUS_LABELS[status]}
                        </option>
                      ))}
                    </Form.Select>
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
