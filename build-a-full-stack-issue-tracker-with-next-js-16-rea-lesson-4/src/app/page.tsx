import { Suspense } from "react";
import { CreateIssueForm } from "@/components/CreateIssueForm";
import { IssueBoard } from "@/components/IssueBoard";
import { IssueFiltersBar } from "@/components/IssueFilters";
import {
  getIssueSummary,
  hasActiveFilters,
  listIssues,
  parseIssueFilters,
} from "@/lib/queries";

interface HomePageProps {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}

export default async function HomePage({ searchParams }: HomePageProps) {
  const rawParams = await searchParams;
  const filters = parseIssueFilters(rawParams);

  const [rows, summary] = await Promise.all([
    listIssues(filters),
    getIssueSummary(),
  ]);

  return (
    <div className="vstack gap-4">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h1 className="h3 fw-bold mb-1">Team Issue Board</h1>
          <p className="text-muted mb-0">
            Create, filter, and triage engineering issues with typed Server Actions.
          </p>
        </div>
        <span className="badge text-bg-light border text-dark px-3 py-2">
          PostgreSQL + Zod Server Actions
        </span>
      </div>

      <div className="row g-3">
        {[
          { label: "Total Issues", value: summary.total, tone: "text-dark" },
          { label: "Open", value: summary.open, tone: "text-primary" },
          { label: "In Progress", value: summary.inProgress, tone: "text-warning-emphasis" },
          { label: "Closed", value: summary.closed, tone: "text-success" },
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

      <CreateIssueForm />

      <Suspense fallback={null}>
        <IssueFiltersBar />
      </Suspense>

      <IssueBoard issues={rows} hasFilters={hasActiveFilters(filters)} />
    </div>
  );
}
