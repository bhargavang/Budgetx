#!/usr/bin/env bash
# MySQL backup for a BudgetX server started by deploy/oracle-setup.sh.
# Dumps every BudgetX database to one gzip file and keeps the newest $KEEP (default 14).
#
#   bash deploy/backup.sh                         # once, by hand
#   crontab -e, then add (nightly at 02:30):
#   30 2 * * * bash $HOME/budgetx/deploy/backup.sh >> $HOME/budgetx-backups/backup.log 2>&1
#
# The dumps stay on this VM, so copy them somewhere else too (for example Oracle Object Storage),
# or losing the VM loses the backups with it.
#
# Restore one dump (replaces the BudgetX databases):
#   gunzip -c <file> | sudo docker compose -f docker-compose.yml -f deploy/docker-compose.prod.yml \
#     exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot'
set -euo pipefail

REPO_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKUP_DIR="${BACKUP_DIR:-$HOME/budgetx-backups}"
KEEP="${KEEP:-14}"
DATABASES="budgetx_users budgetx_emi budgetx_expense budgetx_budget budgetx_ai budgetx_market budgetx_investment budgetx_notification"

if docker info >/dev/null 2>&1; then DOCKER="docker"; else DOCKER="sudo docker"; fi

cd "$REPO_DIR"
mkdir -p "$BACKUP_DIR"
chmod 700 "$BACKUP_DIR"
FILE="$BACKUP_DIR/budgetx-$(date +%Y%m%d-%H%M%S).sql.gz"
trap 'rm -f "$FILE.partial"' EXIT

# The root password is read inside the container from its own environment, so it never shows up
# in `ps`, the cron log or this script.
$DOCKER compose -f docker-compose.yml -f deploy/docker-compose.prod.yml exec -T mysql \
  sh -c "MYSQL_PWD=\"\$MYSQL_ROOT_PASSWORD\" exec mysqldump -uroot --single-transaction --routines --triggers --databases $DATABASES" \
  | gzip > "$FILE.partial"
mv "$FILE.partial" "$FILE"
chmod 600 "$FILE"

# Keep the newest $KEEP dumps.
ls -1t "$BACKUP_DIR"/budgetx-*.sql.gz | tail -n +"$((KEEP + 1))" | while read -r old; do rm -f -- "$old"; done

echo "$(date '+%F %T') wrote $FILE ($(du -h "$FILE" | cut -f1))"
