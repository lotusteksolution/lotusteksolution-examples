import { updateTag } from "next/cache";

export const ISSUES_TAG = "issues";
export const ISSUE_SUMMARY_TAG = "issue-summary";

export function issueTag(id: number): string {
  return `issue-${id}`;
}

export function expireIssueCache(id?: number): void {
  updateTag(ISSUES_TAG);
  updateTag(ISSUE_SUMMARY_TAG);
  if (id !== undefined) {
    updateTag(issueTag(id));
  }
}
