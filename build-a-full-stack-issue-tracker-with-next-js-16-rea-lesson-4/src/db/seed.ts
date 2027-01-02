import type { NewIssue } from "./schema";

export const SAMPLE_ISSUES: NewIssue[] = [
  {
    title: "Fix race condition on OAuth token refresh",
    description:
      "Concurrent API requests occasionally trigger duplicate refresh calls when the access token expires within a 5-second window.",
    status: "open",
    priority: "urgent",
    assignee: "Maya Lin",
  },
  {
    title: "Add CSV export for filtered sprint issues",
    description:
      "Team leads need a one-click CSV download that preserves the active status, priority, and search query filters.",
    status: "in_progress",
    priority: "high",
    assignee: "Devon Park",
  },
  {
    title: "Preserve filter state across browser back navigation",
    description:
      "Returning from an issue detail view should keep the selected status and priority URL parameters intact.",
    status: "in_progress",
    priority: "medium",
    assignee: "Sofia Reyes",
  },
  {
    title: "Increase PostgreSQL statement timeout for bulk archive",
    description:
      "Archiving more than 500 resolved issues at once hits the default 10-second query timeout on staging.",
    status: "open",
    priority: "high",
    assignee: "Liam Chen",
  },
  {
    title: "Improve keyboard focus ring on status selector",
    description:
      "Ensure the inline status select meets WCAG AA focus contrast in both light and high-contrast modes.",
    status: "closed",
    priority: "low",
    assignee: "Maya Lin",
  },
  {
    title: "Document local PostgreSQL seeding workflow",
    description:
      "Add concise instructions explaining how Drizzle connects to local PGlite by default and switches to DATABASE_URL in production.",
    status: "closed",
    priority: "medium",
    assignee: "Unassigned",
  },
];
