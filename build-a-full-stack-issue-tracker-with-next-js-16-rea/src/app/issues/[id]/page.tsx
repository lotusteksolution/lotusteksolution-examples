import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { IssueDetailSkeleton } from "@/components/BoardSkeleton";
import { EditIssueForm } from "@/components/EditIssueForm";
import { PriorityBadge, StatusBadge } from "@/components/IssueBadges";
import { getCachedIssueById } from "@/lib/cached-queries";

interface IssueDetailPageProps {
  params: Promise<{ id: string }>;
}

async function IssueDetailContent({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  const issueId = Number(id);
  const issue = await getCachedIssueById(issueId);

  if (!issue) {
    notFound();
  }

  return (
    <div className="vstack gap-4">
      <div className="card shadow-sm border-0">
        <div className="card-body p-4">
          <div className="d-flex flex-wrap align-items-center gap-2 mb-2">
            <span className="text-muted fw-semibold">#{issue.id}</span>
            <StatusBadge status={issue.status} />
            <PriorityBadge priority={issue.priority} />
          </div>

          <h1 className="h3 fw-bold mb-3">{issue.title}</h1>
          <p className="mb-4 text-body">{issue.description}</p>

          <dl className="row mb-0 small text-muted border-top pt-3">
            <dt className="col-sm-3">Assignee</dt>
            <dd className="col-sm-9">{issue.assignee}</dd>
            <dt className="col-sm-3">Created</dt>
            <dd className="col-sm-9">
              {new Date(issue.createdAt).toISOString().slice(0, 10)}
            </dd>
          </dl>
        </div>
      </div>

      <EditIssueForm issue={issue} />
    </div>
  );
}

export default function IssueDetailPage({ params }: IssueDetailPageProps) {
  return (
    <div className="vstack gap-4">
      <div>
        <Link href="/" className="btn btn-sm btn-outline-secondary">
          &larr; Back to board
        </Link>
      </div>

      <Suspense fallback={<IssueDetailSkeleton />}>
        <IssueDetailContent params={params} />
      </Suspense>
    </div>
  );
}
