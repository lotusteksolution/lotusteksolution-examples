import { desc, eq } from "drizzle-orm";
import { describe, expect, it } from "vitest";
import { createTestDb } from "@/db";
import { issues } from "@/db/schema";
import { SAMPLE_ISSUES } from "@/db/seed";

describe("Drizzle PostgreSQL schema and seed", () => {
  it("creates the issues table and seeds realistic sample issues", async () => {
    const db = await createTestDb({ seed: true });
    const rows = await db.select().from(issues).orderBy(desc(issues.id));

    expect(rows).toHaveLength(SAMPLE_ISSUES.length);
    expect(rows[0].title).toBeTruthy();
    expect(["open", "in_progress", "closed"]).toContain(rows[0].status);
  });

  it("inserts and reads back a typed issue with default values", async () => {
    const db = await createTestDb({ seed: false });
    const [inserted] = await db
      .insert(issues)
      .values({
        title: "Verify Drizzle insert defaults",
        description: "New issues should default to open status and medium priority.",
      })
      .returning();

    expect(inserted.id).toBeGreaterThan(0);
    expect(inserted.status).toBe("open");
    expect(inserted.priority).toBe("medium");
    expect(inserted.assignee).toBe("Unassigned");

    const [loaded] = await db
      .select()
      .from(issues)
      .where(eq(issues.id, inserted.id));

    expect(loaded.title).toBe("Verify Drizzle insert defaults");
  });
});
