#!/usr/bin/env bash
# Git Bash, from any working directory. Import only into a new database.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build
sql=build/easysport_team.sql
{
    # A second run fails here. Use the mysql batch client without --force.
    echo 'CREATE DATABASE easysport_team CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;'
    echo 'USE easysport_team;'
    for file in database/exports/01_railway_schema.sql database/exports/03_local_courts.sql database/hanoi_tournaments_demo.sql; do
        cat "$file"
        echo
    done
    echo 'SELECT sport_type, COUNT(*) AS courts FROM courts GROUP BY sport_type;'
    echo 'SELECT (SELECT COUNT(*) FROM courts) AS courts,
                 (SELECT COUNT(*) FROM court_fields) AS fields,
                 (SELECT COUNT(*) FROM court_resources) AS resources,
                 (SELECT COUNT(*) FROM tournaments) AS tournaments;'
} > "$sql"
if [[ ${1:-} == --sql-only ]]; then
    echo "$sql"
    exit 0
fi
"${MYSQL_BIN:-mysql}" --host=127.0.0.1 --port="${MYSQL_PORT:-3306}" \
    --user="${MYSQL_USER:-root}" --password --default-character-set=utf8mb4 < "$sql"
