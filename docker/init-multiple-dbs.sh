#!/bin/bash
set -e

create_db() {
  local db=$1
  echo ">>> Création base: $db"
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "postgres" \
    -c "SELECT 'CREATE DATABASE $db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = '$db')\gexec"
}

for db in db_customer db_card db_points db_reward db_keycloak; do
  create_db "$db"
done

echo ">>> Toutes les bases créées."
