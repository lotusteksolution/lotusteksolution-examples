import { z } from "zod";
import { ISSUE_PRIORITIES, ISSUE_STATUSES } from "@/db/schema";

export const createIssueSchema = z.object({
  title: z
    .string()
    .trim()
    .min(3, "Title must be at least 3 characters.")
    .max(160, "Title must be 160 characters or fewer."),
  description: z
    .string()
    .trim()
    .min(10, "Description must be at least 10 characters.")
    .max(4000, "Description must be 4,000 characters or fewer."),
  priority: z.enum(ISSUE_PRIORITIES, {
    message: "Choose a valid priority level.",
  }),
  assignee: z
    .string()
    .trim()
    .max(80, "Assignee name must be 80 characters or fewer.")
    .transform((value) => (value.length === 0 ? "Unassigned" : value)),
});

export const updateIssueSchema = createIssueSchema.extend({
  status: z.enum(ISSUE_STATUSES, {
    message: "Choose a valid status.",
  }),
});

export const updateStatusSchema = z.object({
  id: z.coerce.number().int().positive("Issue ID must be a positive integer."),
  status: z.enum(ISSUE_STATUSES, {
    message: "Choose a valid status.",
  }),
});

export interface ActionResult {
  ok: boolean;
  message?: string;
  fieldErrors?: Record<string, string[] | undefined>;
  issueId?: number;
}

export function formatFieldErrors(
  error: z.ZodError,
): Record<string, string[] | undefined> {
  return z.flattenError(error).fieldErrors;
}
