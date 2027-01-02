import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { createTestDb, setDbForTests } from "@/db";
import {
  getIssueById,
  getIssueSummary,
  listIssues,
  parseIssueFilters,
} from "@/lib/queries";

describe("issue filtering and queries", () => {
  beforeEach(async () => {
    const db = await createTestDb({ seed: true });
    setDbForTests(db);
  });

  afterEach(() => {
    setDbForTests(null);
  });

  it("parses valid URL search params and ignores invalid values", () => {
    expect(
      parseIssueFilters({
        status: "open",
        priority: "urgent",
        q: "  oauth  ",
        sort: "priority",
      }),
    ).toEqual({
      status: "open",
      priority: "urgent",
      q: "oauth",
      sort: "priority",
    });

    expect(
      parseIssueFilters({
        status: "archived",
        priority: "super-high",
        sort: "random",
      }),
    ).toEqual({
      status: undefined,
      priority: undefined,
      q: undefined,
      sort: "newest",
    });
  });

  it("filters issues by status, priority, and case-insensitive search query", async () => {
    const openIssues = await listIssues({ status: "open", sort: "newest" });
    expect(openIssues.length).toBeGreaterThan(0);
    expect(openIssues.every((i) => i.status === "open")).toBe(true);

    const searchResults = await listIssues({ q: "OAUTH", sort: "newest" });
    expect(searchResults).toHaveLength(1);
    expect(searchResults[0].title).toContain("OAuth");

    const byAssignee = await listIssues({ q: "Maya Lin", sort: "newest" });
    expect(byAssignee).toHaveLength(2);
  });

  it("sorts issues by highest priority first", async () => {
    const sorted = await listIssues({ sort: "priority" });
    expect(sorted[0].priority).toBe("urgent");
    expect(sorted[sorted.length - 1].priority).toBe("low");
  });

  it("returns summary counts and single issue lookup", async () => {
    const summary = await getIssueSummary();
    expect(summary.total).toBe(6);
    expect(summary.open + summary.inProgress + summary.closed).toBe(summary.total);

    const first = await getIssueById(1);
    expect(first?.id).toBe(1);
    expect(await getIssueById(99999)).toBeNull();
    expect(await getIssueById(-1)).toBeNull();
  });
});
