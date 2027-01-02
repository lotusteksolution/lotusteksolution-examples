import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { createTestDb, setDbForTests } from "@/db";

const { cacheLifeMock, cacheTagMock, updateTagMock } = vi.hoisted(() => ({
  cacheLifeMock: vi.fn(),
  cacheTagMock: vi.fn(),
  updateTagMock: vi.fn(),
}));

vi.mock("next/cache", () => ({
  cacheLife: cacheLifeMock,
  cacheTag: cacheTagMock,
  updateTag: updateTagMock,
}));

import {
  ISSUES_TAG,
  ISSUE_SUMMARY_TAG,
  expireIssueCache,
  issueTag,
} from "@/lib/cache";
import {
  getCachedIssueById,
  getCachedIssueSummary,
  getCachedIssues,
} from "@/lib/cached-queries";

describe("Next.js 16 Cache Components and updateTag", () => {
  beforeEach(async () => {
    const db = await createTestDb({ seed: true });
    setDbForTests(db);
    cacheLifeMock.mockReset();
    cacheTagMock.mockReset();
    updateTagMock.mockReset();
  });

  afterEach(() => {
    setDbForTests(null);
  });

  it("tags cached list, summary, and detail reads with minutes cacheLife", async () => {
    const list = await getCachedIssues({ sort: "newest" });
    expect(list.length).toBe(6);
    expect(cacheLifeMock).toHaveBeenCalledWith("minutes");
    expect(cacheTagMock).toHaveBeenCalledWith(ISSUES_TAG);

    const summary = await getCachedIssueSummary();
    expect(summary.total).toBe(6);
    expect(cacheTagMock).toHaveBeenCalledWith(ISSUE_SUMMARY_TAG);

    const issue = await getCachedIssueById(1);
    expect(issue?.id).toBe(1);
    expect(cacheTagMock).toHaveBeenCalledWith(ISSUES_TAG, issueTag(1));
  });

  it("expires board, summary, and item tags via updateTag on mutation", () => {
    expireIssueCache(42);
    expect(updateTagMock).toHaveBeenCalledTimes(3);
    expect(updateTagMock).toHaveBeenNthCalledWith(1, "issues");
    expect(updateTagMock).toHaveBeenNthCalledWith(2, "issue-summary");
    expect(updateTagMock).toHaveBeenNthCalledWith(3, "issue-42");
  });
});
