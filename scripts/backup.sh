#!/usr/bin/env bash
# Backup do banco do Moodboard (pg_dump compactado) com retenção.
#   ./scripts/backup.sh                       -> grava em ~/moodboard-backups
#   BACKUP_DIR=/mnt/backups BACKUP_KEEP=30 ./scripts/backup.sh
# Agende com cron, por exemplo (todo dia às 03:00):
#   0 3 * * * cd /caminho/do/projeto && ./scripts/backup.sh >> ~/moodboard-backups/backup.log 2>&1
set -euo pipefail

cd "$(dirname "$0")/.."
BACKUP_DIR="${BACKUP_DIR:-$HOME/moodboard-backups}"
KEEP="${BACKUP_KEEP:-14}"

mkdir -p "$BACKUP_DIR"
chmod 700 "$BACKUP_DIR"

FILE="$BACKUP_DIR/moodboard_$(date +%F_%H%M%S).sql.gz"
docker compose exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" "$POSTGRES_DB"' | gzip > "$FILE"

if [ ! -s "$FILE" ]; then
    echo "Backup vazio, algo deu errado." >&2
    rm -f -- "$FILE"
    exit 1
fi
chmod 600 "$FILE"
echo "Backup criado: $FILE ($(du -h "$FILE" | cut -f1))"

# Mantém só os $KEEP mais recentes
ls -1t "$BACKUP_DIR"/moodboard_*.sql.gz 2>/dev/null | tail -n +"$((KEEP + 1))" | while read -r old; do
    rm -f -- "$old"
done
