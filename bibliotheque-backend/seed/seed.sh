#!/bin/sh
set -e

echo "[seed] Attente des tables creees par Hibernate..."
until psql -h db -U bibliotheque -d bibliotheque -tAc "SELECT to_regclass('public.users')" 2>/dev/null | grep -q users; do
  sleep 2
done

echo "[seed] Tables presentes, application de seed.sql"
psql -h db -U bibliotheque -d bibliotheque -v ON_ERROR_STOP=1 -f /seed.sql

echo "[seed] Termine."
