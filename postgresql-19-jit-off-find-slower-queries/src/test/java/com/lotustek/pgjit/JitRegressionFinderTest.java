package com.lotustek.pgjit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lotustek.pgjit.JitRegressionFinder.Finding;
import com.lotustek.pgjit.JitRegressionFinder.Verdict;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class JitRegressionFinderTest {

    private static List<QueryStat> load(String name) throws IOException {
        try (Reader r = new InputStreamReader(
                JitRegressionFinderTest.class.getResourceAsStream("/" + name), StandardCharsets.UTF_8)) {
            return SnapshotCsv.read(r);
        }
    }

    @Test
    void parsesQuotedQueriesWithCommasAndNewlines() throws IOException {
        List<QueryStat> after = load("after.csv");
        assertEquals(4, after.size());
        assertTrue(after.get(0).query().contains("sum(amount), avg(amount)\n  FROM sales"));
        assertEquals(130, after.get(0).calls());
    }

    @Test
    void parsesEscapedDoubleQuotes() throws IOException {
        String csv = "queryid,query,calls,mean_exec_ms,jit_functions,jit_ms\n"
                + "1,\"SELECT \"\"Name\"\" FROM t\",10,1.5,0,0\n";
        QueryStat stat = SnapshotCsv.read(new StringReader(csv)).get(0);
        assertEquals("SELECT \"Name\" FROM t", stat.query());
    }

    @Test
    void flagsQueriesThatLostTheirJitSpeedup() throws IOException {
        List<Finding> findings = new JitRegressionFinder(1.3, 20)
                .compare(load("before.csv"), load("after.csv"));

        Finding first = findings.get(0);
        assertEquals(Verdict.LOST_JIT_SPEEDUP, first.verdict());
        assertTrue(first.after().query().startsWith("SELECT region"));
        assertEquals(4100.0 / 2400.0, first.slowdownRatio(), 1e-9);
        assertEquals(80.0, first.before().jitMsPerCall(), 1e-9);
    }

    @Test
    void matchesOnQueryTextBecauseQueryIdChangesAcrossVersions() throws IOException {
        List<Finding> findings = new JitRegressionFinder(1.3, 20)
                .compare(load("before.csv"), load("after.csv"));
        Finding first = findings.get(0);
        assertEquals("-811", first.before().queryId());
        assertEquals("9001", first.after().queryId());
    }

    @Test
    void separatesJitWinsFromOtherSlowdowns() throws IOException {
        List<Finding> findings = new JitRegressionFinder(1.3, 20)
                .compare(load("before.csv"), load("after.csv"));

        assertEquals(List.of(Verdict.LOST_JIT_SPEEDUP, Verdict.JIT_WAS_HURTING,
                        Verdict.SLOWER_FOR_OTHER_REASONS),
                findings.stream().map(Finding::verdict).toList());
        assertTrue(findings.get(1).after().query().contains("FROM events"));
        assertTrue(findings.get(2).after().query().contains("c.email"));
    }

    @Test
    void ignoresNoiseBelowTheRatio() throws IOException {
        List<Finding> findings = new JitRegressionFinder(1.3, 20)
                .compare(load("before.csv"), load("after.csv"));
        assertTrue(findings.stream().noneMatch(f -> f.after().query().contains("WHERE id = $1")));
    }

    @Test
    void rejectsRatioThatWouldFlagEverything() {
        assertThrows(IllegalArgumentException.class, () -> new JitRegressionFinder(1.0, 1));
    }

    @Test
    void rendersOneLinePerFinding() throws IOException {
        String report = JitReport.render(new JitRegressionFinder(1.3, 20)
                .compare(load("before.csv"), load("after.csv")));
        assertEquals(3, report.lines().count());
        assertTrue(report.startsWith("LOST_JIT_SPEEDUP"));
    }
}
