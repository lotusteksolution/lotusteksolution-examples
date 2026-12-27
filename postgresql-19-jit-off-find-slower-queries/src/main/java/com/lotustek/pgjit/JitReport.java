package com.lotustek.pgjit;

import com.lotustek.pgjit.JitRegressionFinder.Finding;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Locale;

/** Usage: java com.lotustek.pgjit.JitReport before.csv after.csv */
public final class JitReport {

    private JitReport() {
    }

    public static String render(List<Finding> findings) {
        StringBuilder out = new StringBuilder();
        for (Finding f : findings) {
            out.append(String.format(Locale.ROOT,
                    "%-24s %8.1f ms -> %8.1f ms  x%.2f  jit %.1f ms/call  %s%n",
                    f.verdict(), f.before().meanExecMs(), f.after().meanExecMs(),
                    f.slowdownRatio(), f.before().jitMsPerCall(), shorten(f.after().query())));
        }
        return out.toString();
    }

    private static String shorten(String sql) {
        String flat = sql.strip().replaceAll("\\s+", " ");
        return flat.length() <= 60 ? flat : flat.substring(0, 57) + "...";
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("usage: JitReport before.csv after.csv");
            System.exit(2);
        }
        try (Reader before = new FileReader(args[0]); Reader after = new FileReader(args[1])) {
            List<Finding> findings = new JitRegressionFinder(1.3, 20)
                    .compare(SnapshotCsv.read(before), SnapshotCsv.read(after));
            System.out.print(render(findings));
        }
    }
}
