package com.lotustek.pgjit;

/** One row of the snapshot.sql output (one normalized statement from pg_stat_statements). */
public record QueryStat(String queryId, String query, long calls,
                        double meanExecMs, long jitFunctions, double jitMs) {

    /** True if PostgreSQL compiled anything with JIT for this statement. */
    public boolean usedJit() {
        return jitFunctions > 0;
    }

    /** Average JIT compile time per call, in milliseconds. */
    public double jitMsPerCall() {
        return calls == 0 ? 0 : jitMs / calls;
    }

    /**
     * queryid is not guaranteed to be stable across major versions,
     * so we match snapshots on the normalized query text instead.
     */
    public String matchKey() {
        return query.strip().replaceAll("\\s+", " ").toLowerCase();
    }
}
