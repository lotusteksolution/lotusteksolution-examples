import { and, asc, desc, eq, ilike, or, sql, type SQL } from "drizzle-orm";
import { getDb } from "@/db";
import {
  ISSUE_PRIORITIES,
  ISSUE_STATUSES,
  issues,
  type Issue,
  type IssuePriority,
  type IssueStatus,
} from "@/db/schema";

export const ISSUE_SORTS = ["newest", "oldest", "priority"] as const;
export type IssueSort = (typeof ISSUE_SORTS)[number];

export interface IssueFilters {
  status?: IssueStatus;
  priority?: IssuePriority;
  q?: string;
  sort: IssueSort;
}

export interface IssueSummary {
  total: number;
  open: number;
  inProgress: number;
  closed: number;
}

function firstString(value: string | string[] | undefined): string | undefined {
  if (Array.isArray(value)) return value[0];
  return value;
}

export function parseIssueFilters(
  raw: Record<string, string | string[] | undefined>,
): IssueFilters {
  const statusRaw = firstString(raw.status);
  const priorityRaw = firstString(raw.priority);
  const sortRaw = firstString(raw.sort);
  const qRaw = firstString(raw.q)?.trim();

  const status = ISSUE_STATUSES.includes(statusRaw as IssueStatus)
    ? (statusRaw as IssueStatus)
    : undefined;
  const priority = ISSUE_PRIORITIES.includes(priorityRaw as IssuePriority)
    ? (priorityRaw as IssuePriority)
    : undefined;
  const sort = ISSUE_SORTS.includes(sortRaw as IssueSort)
    ? (sortRaw as IssueSort)
    : "newest";

  return {
    status,
    priority,
    q: qRaw ? qRaw.slice(0, 100) : undefined,
    sort,
  };
}

export function hasActiveFilters(filters: IssueFilters): boolean {
  return Boolean(
    filters.status || filters.priority || filters.q || filters.sort !== "newest",
  );
}

const priorityRank = sql<number>`CASE ${issues.priority}
  WHEN 'urgent' THEN 4
  WHEN 'high' THEN 3
  WHEN 'medium' THEN 2
  ELSE 1
END`;

export async function listIssues(filters: IssueFilters): Promise<Issue[]> {
  const db = await getDb();
  const conditions: SQL[] = [];

  if (filters.status) {
    conditions.push(eq(issues.status, filters.status));
  }
  if (filters.priority) {
    conditions.push(eq(issues.priority, filters.priority));
  }
  if (filters.q) {
    const pattern = `%${filters.q}%`;
    const searchMatch = or(
      ilike(issues.title, pattern),
      ilike(issues.description, pattern),
      ilike(issues.assignee, pattern),
    );
    if (searchMatch) {
      conditions.push(searchMatch);
    }
  }

  const orderBy =
    filters.sort === "oldest"
      ? [asc(issues.createdAt), asc(issues.id)]
      : filters.sort === "priority"
        ? [desc(priorityRank), desc(issues.id)]
        : [desc(issues.createdAt), desc(issues.id)];

  const query = db.select().from(issues);
  if (conditions.length > 0) {
    return query.where(and(...conditions)).orderBy(...orderBy);
  }
  return query.orderBy(...orderBy);
}

export async function getIssueSummary(): Promise<IssueSummary> {
  const db = await getDb();
  const rows = await db
    .select({
      status: issues.status,
      total: sql<number>`count(*)::int`,
    })
    .from(issues)
    .groupBy(issues.status);

  const summary: IssueSummary = {
    total: 0,
    open: 0,
    inProgress: 0,
    closed: 0,
  };

  for (const row of rows) {
    const n = Number(row.total);
    summary.total += n;
    if (row.status === "open") summary.open = n;
    if (row.status === "in_progress") summary.inProgress = n;
    if (row.status === "closed") summary.closed = n;
  }

  return summary;
}

export async function getIssueById(id: number): Promise<Issue | null> {
  if (!Number.isInteger(id) || id <= 0) {
    return null;
  }
  const db = await getDb();
  const [issue] = await db.select().from(issues).where(eq(issues.id, id));
  return issue ?? null;
}
