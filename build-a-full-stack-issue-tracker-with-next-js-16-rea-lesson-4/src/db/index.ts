import { PGlite } from "@electric-sql/pglite";
import { count, sql } from "drizzle-orm";
import { drizzle as drizzleNodePg } from "drizzle-orm/node-postgres";
import type { PgDatabase, PgQueryResultHKT } from "drizzle-orm/pg-core";
import { drizzle as drizzlePglite } from "drizzle-orm/pglite";
import { Pool } from "pg";
import * as schema from "./schema";
import { SAMPLE_ISSUES } from "./seed";

export type AppDb = PgDatabase<PgQueryResultHKT, typeof schema>;

const CREATE_ISSUES_TABLE_SQL = sql`
  CREATE TABLE IF NOT EXISTS issues (
    id SERIAL PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'open',
    priority VARCHAR(24) NOT NULL DEFAULT 'medium',
    assignee VARCHAR(80) NOT NULL DEFAULT 'Unassigned',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
  );
`;

const globalForDb = globalThis as typeof globalThis & {
  __issueTrackerDb?: AppDb;
  __issueTrackerInit?: Promise<AppDb>;
  __issueTrackerTestDb?: AppDb | null;
};

async function ensureSchemaAndSeed(db: AppDb, seed: boolean): Promise<AppDb> {
  await db.execute(CREATE_ISSUES_TABLE_SQL);
  if (seed) {
    const [{ total }] = await db.select({ total: count() }).from(schema.issues);
    if (Number(total) === 0) {
      await db.insert(schema.issues).values(SAMPLE_ISSUES);
    }
  }
  return db;
}

function createRuntimeDb(): AppDb {
  if (process.env.DATABASE_URL) {
    const pool = new Pool({ connectionString: process.env.DATABASE_URL });
    return drizzleNodePg({ client: pool, schema }) as unknown as AppDb;
  }

  const useMemory =
    Boolean(process.env.VITEST) ||
    process.env.NODE_ENV === "test" ||
    process.env.NEXT_PHASE === "phase-production-build";

  const client = useMemory
    ? new PGlite()
    : new PGlite(process.env.PGLITE_DATA_DIR ?? "./.pglite-data");

  return drizzlePglite({ client, schema }) as unknown as AppDb;
}

export async function getDb(): Promise<AppDb> {
  if (globalForDb.__issueTrackerTestDb) {
    return globalForDb.__issueTrackerTestDb;
  }
  if (!globalForDb.__issueTrackerInit) {
    const db = globalForDb.__issueTrackerDb ?? createRuntimeDb();
    globalForDb.__issueTrackerDb = db;
    globalForDb.__issueTrackerInit = ensureSchemaAndSeed(db, true);
  }
  return globalForDb.__issueTrackerInit;
}

export async function createTestDb(options: { seed?: boolean } = {}): Promise<AppDb> {
  const client = new PGlite();
  const db = drizzlePglite({ client, schema }) as unknown as AppDb;
  await ensureSchemaAndSeed(db, options.seed ?? true);
  return db;
}

export function setDbForTests(db: AppDb | null): void {
  globalForDb.__issueTrackerTestDb = db;
}
