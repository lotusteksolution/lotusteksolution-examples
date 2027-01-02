import { cacheLife, cacheTag } from "next/cache";
import type { Issue } from "@/db/schema";
import { ISSUES_TAG, ISSUE_SUMMARY_TAG, issueTag } from "@/lib/cache";
import {
  getIssueById,
  getIssueSummary,
  listIssues,
  type IssueFilters,
  type IssueSummary,
} from "@/lib/queries";

export async function getCachedIssues(filters: IssueFilters): Promise<Issue[]> {
  "use cache";
  cacheLife("minutes");
  cacheTag(ISSUES_TAG);
  return listIssues(filters);
}

export async function getCachedIssueSummary(): Promise<IssueSummary> {
  "use cache";
  cacheLife("minutes");
  cacheTag(ISSUE_SUMMARY_TAG);
  return getIssueSummary();
}

export async function getCachedIssueById(id: number): Promise<Issue | null> {
  "use cache";
  cacheLife("minutes");
  cacheTag(ISSUES_TAG, issueTag(id));
  return getIssueById(id);
}
