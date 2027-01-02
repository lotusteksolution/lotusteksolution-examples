"use server";

import { eq } from "drizzle-orm";
import { revalidatePath } from "next/cache";
import { getDb } from "@/db";
import { issues, type IssueStatus } from "@/db/schema";
import {
  createIssueSchema,
  formatFieldErrors,
  updateIssueSchema,
  updateStatusSchema,
  type ActionResult,
} from "@/lib/validation";

export async function createIssueAction(
  _prevState: ActionResult,
  formData: FormData,
): Promise<ActionResult> {
  const parsed = createIssueSchema.safeParse({
    title: String(formData.get("title") ?? ""),
    description: String(formData.get("description") ?? ""),
    priority: String(formData.get("priority") ?? "medium"),
    assignee: String(formData.get("assignee") ?? ""),
  });

  if (!parsed.success) {
    return {
      ok: false,
      message: "Please fix the highlighted fields.",
      fieldErrors: formatFieldErrors(parsed.error),
    };
  }

  const db = await getDb();
  const [created] = await db
    .insert(issues)
    .values({
      title: parsed.data.title,
      description: parsed.data.description,
      priority: parsed.data.priority,
      assignee: parsed.data.assignee,
      status: "open",
    })
    .returning();

  revalidatePath("/");

  return {
    ok: true,
    message: `Created issue #${created.id}.`,
    issueId: created.id,
  };
}

export async function updateIssueAction(
  id: number,
  _prevState: ActionResult,
  formData: FormData,
): Promise<ActionResult> {
  if (!Number.isInteger(id) || id <= 0) {
    return { ok: false, message: "Invalid issue ID." };
  }

  const parsed = updateIssueSchema.safeParse({
    title: String(formData.get("title") ?? ""),
    description: String(formData.get("description") ?? ""),
    status: String(formData.get("status") ?? "open"),
    priority: String(formData.get("priority") ?? "medium"),
    assignee: String(formData.get("assignee") ?? ""),
  });

  if (!parsed.success) {
    return {
      ok: false,
      message: "Please fix the highlighted fields.",
      fieldErrors: formatFieldErrors(parsed.error),
    };
  }

  const db = await getDb();
  const [updated] = await db
    .update(issues)
    .set({
      title: parsed.data.title,
      description: parsed.data.description,
      status: parsed.data.status,
      priority: parsed.data.priority,
      assignee: parsed.data.assignee,
      updatedAt: new Date(),
    })
    .where(eq(issues.id, id))
    .returning();

  if (!updated) {
    return { ok: false, message: "Issue not found." };
  }

  revalidatePath("/");
  revalidatePath(`/issues/${id}`);

  return {
    ok: true,
    message: `Saved changes to issue #${updated.id}.`,
    issueId: updated.id,
  };
}

export async function updateIssueStatusAction(
  id: number,
  status: IssueStatus,
): Promise<ActionResult> {
  const parsed = updateStatusSchema.safeParse({ id, status });
  if (!parsed.success) {
    return {
      ok: false,
      message: "Invalid issue status update.",
      fieldErrors: formatFieldErrors(parsed.error),
    };
  }

  const db = await getDb();
  const [updated] = await db
    .update(issues)
    .set({
      status: parsed.data.status,
      updatedAt: new Date(),
    })
    .where(eq(issues.id, parsed.data.id))
    .returning();

  if (!updated) {
    return { ok: false, message: "Issue not found." };
  }

  revalidatePath("/");
  revalidatePath(`/issues/${parsed.data.id}`);

  return {
    ok: true,
    message: `Updated issue #${updated.id} status.`,
    issueId: updated.id,
  };
}

export async function deleteIssueAction(id: number): Promise<ActionResult> {
  if (!Number.isInteger(id) || id <= 0) {
    return { ok: false, message: "Invalid issue ID." };
  }

  const db = await getDb();
  const [deleted] = await db
    .delete(issues)
    .where(eq(issues.id, id))
    .returning();

  if (!deleted) {
    return { ok: false, message: "Issue not found." };
  }

  revalidatePath("/");

  return {
    ok: true,
    message: `Deleted issue #${deleted.id}.`,
    issueId: deleted.id,
  };
}
