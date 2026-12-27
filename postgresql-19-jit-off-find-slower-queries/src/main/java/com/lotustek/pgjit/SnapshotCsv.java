package com.lotustek.pgjit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reads the CSV that `psql --csv -f snapshot.sql` writes. */
public final class SnapshotCsv {

    private SnapshotCsv() {
    }

    public static List<QueryStat> read(Reader source) throws IOException {
        List<List<String>> rows = parse(new BufferedReader(source));
        if (rows.isEmpty()) {
            return List.of();
        }
        Map<String, Integer> col = new HashMap<>();
        List<String> header = rows.get(0);
        for (int i = 0; i < header.size(); i++) {
            col.put(header.get(i).strip(), i);
        }
        List<QueryStat> stats = new ArrayList<>();
        for (List<String> r : rows.subList(1, rows.size())) {
            stats.add(new QueryStat(
                    r.get(col.get("queryid")),
                    r.get(col.get("query")),
                    Long.parseLong(r.get(col.get("calls"))),
                    Double.parseDouble(r.get(col.get("mean_exec_ms"))),
                    Long.parseLong(r.get(col.get("jit_functions"))),
                    Double.parseDouble(r.get(col.get("jit_ms")))));
        }
        return stats;
    }

    /** Minimal RFC 4180 parser: quoted fields may hold commas, quotes ("") and newlines. */
    private static List<List<String>> parse(BufferedReader in) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        int c;
        while ((c = in.read()) != -1) {
            char ch = (char) c;
            if (quoted) {
                if (ch == '"') {
                    in.mark(1);
                    if (in.read() == '"') {
                        field.append('"');
                    } else {
                        in.reset();
                        quoted = false;
                    }
                } else {
                    field.append(ch);
                }
            } else if (ch == '"') {
                quoted = true;
            } else if (ch == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (ch == '\n') {
                row.add(field.toString());
                field.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
            } else if (ch != '\r') {
                field.append(ch);
            }
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }
}
