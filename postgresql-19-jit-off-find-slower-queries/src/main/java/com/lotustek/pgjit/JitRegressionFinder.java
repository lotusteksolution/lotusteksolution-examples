package com.lotustek.pgjit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Compares a JIT-on snapshot with a PostgreSQL 19 (JIT-off) snapshot. */
public final class JitRegressionFinder {

    public enum Verdict {
        /** Used JIT before, slower now: candidate for turning JIT back on. */
        LOST_JIT_SPEEDUP,
        /** Used JIT before, faster now: JIT was costing more than it saved. */
        JIT_WAS_HURTING,
        /** Never used JIT but slower now: look elsewhere (plan change, stats, I/O). */
        SLOWER_FOR_OTHER_REASONS
    }

    public record Finding(QueryStat before, QueryStat after, Verdict verdict) {

        public double slowdownRatio() {
            return after.meanExecMs() / before.meanExecMs();
        }

        /** Extra milliseconds per call times calls: how much this change costs you in total. */
        public double extraTotalMs() {
            return (after.meanExecMs() - before.meanExecMs()) * after.calls();
        }
    }

    private final double minRatio;
    private final long minCalls;

    /**
     * @param minRatio a query counts as slower only if after/before mean time is at least this
     * @param minCalls ignore statements with fewer calls than this in the new snapshot
     */
    public JitRegressionFinder(double minRatio, long minCalls) {
        if (minRatio <= 1.0) {
            throw new IllegalArgumentException("minRatio must be greater than 1.0");
        }
        this.minRatio = minRatio;
        this.minCalls = minCalls;
    }

    public List<Finding> compare(List<QueryStat> before, List<QueryStat> after) {
        Map<String, QueryStat> old = before.stream()
                .collect(Collectors.toMap(QueryStat::matchKey, Function.identity(), (a, b) -> a));

        List<Finding> findings = new ArrayList<>();
        for (QueryStat now : after) {
            QueryStat then = old.get(now.matchKey());
            if (then == null || now.calls() < minCalls || then.meanExecMs() <= 0) {
                continue;
            }
            double ratio = now.meanExecMs() / then.meanExecMs();
            if (then.usedJit() && ratio >= minRatio) {
                findings.add(new Finding(then, now, Verdict.LOST_JIT_SPEEDUP));
            } else if (then.usedJit() && ratio <= 1.0 / minRatio) {
                findings.add(new Finding(then, now, Verdict.JIT_WAS_HURTING));
            } else if (!then.usedJit() && ratio >= minRatio) {
                findings.add(new Finding(then, now, Verdict.SLOWER_FOR_OTHER_REASONS));
            }
        }
        findings.sort(Comparator.comparing(Finding::verdict)
                .thenComparing(Comparator.comparingDouble(Finding::extraTotalMs).reversed()));
        return findings;
    }
}
