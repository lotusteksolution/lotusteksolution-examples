-- Run on 8.0. Every row returned is something to fix before the upgrade.

-- 1. Accounts that cannot log in on 8.4
SELECT 'old login' AS problem, CONCAT(user, '@', host) AS name
FROM mysql.user
WHERE plugin = 'mysql_native_password';

-- 2. Stored code that uses removed replication statements (stops the upgrade)
SELECT 'old replication syntax' AS problem, CONCAT(db, '.', name) AS name
FROM (
    SELECT routine_schema AS db, routine_name AS name, routine_definition AS body
    FROM information_schema.routines
    UNION ALL
    SELECT event_schema, event_name, event_definition FROM information_schema.events
    UNION ALL
    SELECT trigger_schema, trigger_name, action_statement FROM information_schema.triggers
) AS stored_code
WHERE db <> 'sys'
  AND REGEXP_LIKE(body, '(show|start|stop|reset|change|purge)[[:space:]]+(slave|master)', 'i');

-- 3. Foreign keys that point at a non-unique column (cannot be re-created on 8.4)
SELECT 'non-unique foreign key' AS problem, CONCAT(constraint_schema, '.', constraint_name) AS name
FROM information_schema.referential_constraints
WHERE unique_constraint_name IS NULL;
