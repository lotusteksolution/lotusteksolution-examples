import { pgTable, serial, text, timestamp, varchar } from "drizzle-orm/pg-core";

export const ISSUE_STATUSES = ["open", "in_progress", "closed"] as const;
export type IssueStatus = (typeof ISSUE_STATUSES)[number];

export const ISSUE_PRIORITIES = ["low", "medium", "high", "urgent"] as const;
export type IssuePriority = (typeof ISSUE_PRIORITIES)[number];

export const issues = pgTable("issues", {
  id: serial("id").primaryKey(),
  title: varchar("title", { length: 160 }).notNull(),
  description: text("description").notNull(),
  status: varchar("status", { length: 24 })
    .$type<IssueStatus>()
    .notNull()
    .default("open"),
  priority: varchar("priority", { length: 24 })
    .$type<IssuePriority>()
    .notNull()
    .default("medium"),
  assignee: varchar("assignee", { length: 80 }).notNull().default("Unassigned"),
  createdAt: timestamp("created_at", { withTimezone: true })
    .defaultNow()
    .notNull(),
  updatedAt: timestamp("updated_at", { withTimezone: true })
    .defaultNow()
    .notNull(),
});

export type Issue = typeof issues.$inferSelect;
export type NewIssue = typeof issues.$inferInsert;
