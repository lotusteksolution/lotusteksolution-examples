import type { Issue, IssueStatus } from "@/db/schema";

export interface OptimisticStatusUpdate {
  id: number;
  status: IssueStatus;
}

export function applyOptimisticStatus(
  currentIssues: Issue[],
  update: OptimisticStatusUpdate,
): Issue[] {
  return currentIssues.map((issue) =>
    issue.id === update.id ? { ...issue, status: update.status } : issue,
  );
}
