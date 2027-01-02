import { desc } from "drizzle-orm";
import { PriorityBadge, StatusBadge } from "@/components/IssueBadges";
import { getDb } from "@/db";
import { issues } from "@/db/schema";

export default async function HomePage() {
  const db = await getDb();
  const rows = await db
    .select()
    .from(issues)
    .orderBy(desc(issues.createdAt), desc(issues.id));

  const openCount = rows.filter((i) => i.status === "open").length;
  const inProgressCount = rows.filter((i) => i.status === "in_progress").length;
  const closedCount = rows.filter((i) => i.status === "closed").length;

  return (
    <div className="vstack gap-4">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h1 className="h3 fw-bold mb-1">Team Issue Board</h1>
          <p className="text-muted mb-0">
            Track bugs, sprint work, and release blockers backed by PostgreSQL and Drizzle ORM.
          </p>
        </div>
        <span className="badge text-bg-light border text-dark px-3 py-2">
          PostgreSQL + Drizzle ORM
        </span>
      </div>

      <div className="row g-3">
        {[
          { label: "Total Issues", value: rows.length, tone: "text-dark" },
          { label: "Open", value: openCount, tone: "text-primary" },
          { label: "In Progress", value: inProgressCount, tone: "text-warning-emphasis" },
          { label: "Closed", value: closedCount, tone: "text-success" },
        ].map((metric) => (
          <div className="col-6 col-md-3" key={metric.label}>
            <div className="card shadow-sm border-0 metric-card h-100">
              <div className="card-body">
                <div className="small text-muted fw-semibold text-uppercase">
                  {metric.label}
                </div>
                <div className={`display-6 fw-bold mt-1 ${metric.tone}`}>
                  {metric.value}
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className="card shadow-sm border-0">
        <div className="card-header bg-white py-3 d-flex justify-content-between align-items-center">
          <h2 className="h5 mb-0 fw-semibold">Active Issues</h2>
          <span className="small text-muted">{rows.length} issues</span>
        </div>
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th scope="col">Issue</th>
                <th scope="col">Status</th>
                <th scope="col">Priority</th>
                <th scope="col">Assignee</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((issue) => (
                <tr key={issue.id} className="issue-row">
                  <td>
                    <div className="fw-semibold text-dark">
                      #{issue.id} {issue.title}
                    </div>
                    <div className="small text-muted text-truncate" style={{ maxWidth: 520 }}>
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
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
