import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { createTestDb, setDbForTests } from "@/db";
import type { Issue } from "@/db/schema";
import { applyOptimisticStatus } from "@/lib/optimistic";

const { updateTagMock } = vi.hoisted(() => ({
  updateTagMock: vi.fn(),
}));

vi.mock("next/cache", () => ({
  updateTag: updateTagMock,
}));

import { updateIssueStatusAction } from "@/app/actions";

const BASE_ISSUES: Issue[] = [
  {
    id: 1,
    title: "Fix OAuth refresh race condition",
    description: "Concurrent requests refresh twice.",
    status: "open",
    priority: "urgent",
    assignee: "Maya Lin",
    createdAt: new Date("2027-01-01T10:00:00Z"),
    updatedAt: new Date("2027-01-01T10:00:00Z"),
  },
  {
    id: 2,
    title: "Export CSV for sprint issues",
    description: "Preserve active URL filters.",
    status: "in_progress",
    priority: "high",
    assignee: "Devon Park",
    createdAt: new Date("2027-01-01T11:00:00Z"),
    updatedAt: new Date("2027-01-01T11:00:00Z"),
  },
];

describe("optimistic status updates and rollback safety", () => {
  beforeEach(async () => {
    const db = await createTestDb({ seed: true });
    setDbForTests(db);
    updateTagMock.mockReset();
  });

  afterEach(() => {
    setDbForTests(null);
  });

  it("immutably updates only the matching issue status", () => {
    const next = applyOptimisticStatus(BASE_ISSUES, {
      id: 1,
      status: "in_progress",
    });

    expect(next[0].status).toBe("in_progress");
    expect(next[1].status).toBe("in_progress");
    expect(BASE_ISSUES[0].status).toBe("open");
    expect(next[1]).toBe(BASE_ISSUES[1]);
  });

  it("returns an error result for missing issues so the UI rolls back cleanly", async () => {
    const result = await updateIssueStatusAction(99999, "closed");
    expect(result.ok).toBe(false);
    expect(result.message).toBe("Issue not found.");
    expect(updateTagMock).not.toHaveBeenCalled();
  });
});
