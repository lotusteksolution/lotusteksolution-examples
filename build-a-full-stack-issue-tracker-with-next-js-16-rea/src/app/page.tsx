import { Suspense } from "react";
import {
  BoardSkeleton,
  FiltersSkeleton,
  SummarySkeleton,
} from "@/components/BoardSkeleton";
import { CreateIssueForm } from "@/components/CreateIssueForm";
import { IssueBoard } from "@/components/IssueBoard";
import { IssueFiltersBar } from "@/components/IssueFilters";
import { getCachedIssueSummary, getCachedIssues } from "@/lib/cached-queries";
import { hasActiveFilters, parseIssueFilters } from "@/lib/queries";

interface HomePageProps {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}

async function SummaryMetrics() {
  const summary = await getCachedIssueSummary();

  return (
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
  );
}

async function FilteredIssueBoard({
  searchParams,
}: {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}) {
  const rawParams = await searchParams;
  const filters = parseIssueFilters(rawParams);
  const rows = await getCachedIssues(filters);

  return <IssueBoard issues={rows} hasFilters={hasActiveFilters(filters)} />;
}

export default function HomePage({ searchParams }: HomePageProps) {
  return (
    <div className="vstack gap-4">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h1 className="h3 fw-bold mb-1">Team Issue Board</h1>
          <p className="text-muted mb-0">
            Instant optimistic triage, Next.js 16 Cache Components, and PostgreSQL via Drizzle ORM.
          </p>
        </div>
        <span className="badge text-bg-light border text-dark px-3 py-2">
          Next.js 16 + React 19
        </span>
      </div>

      <Suspense fallback={<SummarySkeleton />}>
        <SummaryMetrics />
      </Suspense>

      <CreateIssueForm />

      <Suspense fallback={<FiltersSkeleton />}>
        <IssueFiltersBar />
      </Suspense>

      <Suspense fallback={<BoardSkeleton />}>
        <FilteredIssueBoard searchParams={searchParams} />
      </Suspense>
    </div>
  );
}
