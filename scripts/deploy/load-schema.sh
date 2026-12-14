#!/usr/bin/env bash
cd "$(dirname "$0")/../.." || exit 1
: "${DB_HOST:?}" "${DB_PORT:?}" "${DB_NAME:?}" "${DB_USER:?}" "${DB_PASSWORD:?}"
MYSQL_PWD="$DB_PASSWORD" docker run --rm -i -e MYSQL_PWD mysql:8.4 \
    mysql --ssl-mode=REQUIRED -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" "$DB_NAME" < 01_schema.sql
