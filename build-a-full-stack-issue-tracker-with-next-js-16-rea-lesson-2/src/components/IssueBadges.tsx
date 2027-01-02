import type { IssuePriority, IssueStatus } from "@/db/schema";

export const STATUS_LABELS: Record<IssueStatus, string> = {
  open: "Open",
  in_progress: "In Progress",
  closed: "Closed",
};

export const PRIORITY_LABELS: Record<IssuePriority, string> = {
  low: "Low",
  medium: "Medium",
  high: "High",
  urgent: "Urgent",
};

const STATUS_CLASSES: Record<IssueStatus, string> = {
  open: "text-bg-primary",
  in_progress: "text-bg-warning",
  closed: "text-bg-success",
};

const PRIORITY_CLASSES: Record<IssuePriority, string> = {
  low: "text-bg-secondary",
  medium: "text-bg-info",
  high: "text-bg-warning",
  urgent: "text-bg-danger",
};

export function StatusBadge({ status }: { status: IssueStatus }) {
  return (
    <span className={`badge rounded-pill ${STATUS_CLASSES[status]}`}>
      {STATUS_LABELS[status]}
    </span>
  );
}

export function PriorityBadge({ priority }: { priority: IssuePriority }) {
  return (
    <span className={`badge ${PRIORITY_CLASSES[priority]}`}>
      {PRIORITY_LABELS[priority]}
    </span>
  );
}
