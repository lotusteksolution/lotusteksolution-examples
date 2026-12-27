-- Run once on the old server (JIT on) and once on PostgreSQL 19 (JIT off):
--   psql -X -d app --csv -f snapshot.sql > before.csv
--   psql -X -d app --csv -f snapshot.sql > after.csv
SELECT queryid,
       query,
       calls,
       round(mean_exec_time::numeric, 3) AS mean_exec_ms,
       jit_functions,
       round((jit_generation_time + jit_inlining_time
            + jit_optimization_time + jit_emission_time)::numeric, 3) AS jit_ms
FROM pg_stat_statements
WHERE calls >= 5
ORDER BY total_exec_time DESC
LIMIT 500;
