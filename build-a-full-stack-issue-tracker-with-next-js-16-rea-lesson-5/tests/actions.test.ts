import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { createTestDb, setDbForTests } from "@/db";
import { getIssueById } from "@/lib/queries";

const { updateTagMock } = vi.hoisted(() => ({
  updateTagMock: vi.fn(),
}));

vi.mock("next/cache", () => ({
  updateTag: updateTagMock,
}));

import {
  createIssueAction,
  deleteIssueAction,
  updateIssueAction,
  updateIssueStatusAction,
} from "@/app/actions";

function makeFormData(entries: Record<string, string>): FormData {
  const fd = new FormData();
  for (const [key, value] of Object.entries(entries)) {
    fd.set(key, value);
  }
  return fd;
}

describe("Zod-validated Server Actions", () => {
  beforeEach(async () => {
    const db = await createTestDb({ seed: true });
    setDbForTests(db);
    updateTagMock.mockReset();
  });

  afterEach(() => {
    setDbForTests(null);
  });

  it("rejects invalid form payloads with field-level Zod errors", async () => {
    const fd = makeFormData({
      title: "Hi",
      description: "Too short",
      priority: "extreme",
      assignee: "",
    });

    const result = await createIssueAction({ ok: false }, fd);
    expect(result.ok).toBe(false);
    expect(result.fieldErrors?.title?.[0]).toContain("at least 3");
    expect(result.fieldErrors?.description?.[0]).toContain("at least 10");
    expect(result.fieldErrors?.priority?.[0]).toBeTruthy();
    expect(updateTagMock).not.toHaveBeenCalled();
  });

  it("creates, updates, transitions status, and deletes an issue", async () => {
    const createResult = await createIssueAction(
      { ok: false },
      makeFormData({
        title: "Add keyboard shortcut for quick search",
        description: "Pressing slash should focus the board search box immediately.",
        priority: "high",
        assignee: "",
      }),
    );

    expect(createResult.ok).toBe(true);
    expect(createResult.issueId).toBeGreaterThan(0);
    expect(updateTagMock).toHaveBeenCalledWith("issues");
    expect(updateTagMock).toHaveBeenCalledWith("issue-summary");
    expect(updateTagMock).toHaveBeenCalledWith(`issue-${createResult.issueId}`);

    const created = await getIssueById(createResult.issueId!);
    expect(created?.assignee).toBe("Unassigned");
    expect(created?.status).toBe("open");

    const updateResult = await updateIssueAction(
      createResult.issueId!,
      { ok: false },
      makeFormData({
        title: "Add slash shortcut for board search",
        description: "Pressing / focuses the board search field and selects existing text.",
        status: "in_progress",
        priority: "urgent",
        assignee: "Maya Lin",
      }),
    );

    expect(updateResult.ok).toBe(true);
    const updated = await getIssueById(createResult.issueId!);
    expect(updated?.status).toBe("in_progress");
    expect(updated?.priority).toBe("urgent");
    expect(updated?.assignee).toBe("Maya Lin");

    const statusResult = await updateIssueStatusAction(
      createResult.issueId!,
      "closed",
    );
    expect(statusResult.ok).toBe(true);
    expect((await getIssueById(createResult.issueId!))?.status).toBe("closed");

    const deleteResult = await deleteIssueAction(createResult.issueId!);
    expect(deleteResult.ok).toBe(true);
    expect(await getIssueById(createResult.issueId!)).toBeNull();
  });
});
