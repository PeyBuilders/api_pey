#!/usr/bin/env bash
cd "$(dirname "$0")/../.." || exit 1
set -a; . ./.env; set +a
export CONTRACT_DB=pey_contract_test
DIR=scripts/contract
LOG=target/contract-api.log
my(){ docker exec -i -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" pey_mysql mysql -uroot "$@"; }

./mvnw -q clean package -DskipTests || exit 1
my -e "DROP DATABASE IF EXISTS $CONTRACT_DB; CREATE DATABASE $CONTRACT_DB" || exit 1
my "$CONTRACT_DB" < 01_schema.sql || exit 1

python3 $DIR/fake_pey.py & PEY=$!
DB_HOST=127.0.0.1 DB_PORT=3307 DB_NAME=$CONTRACT_DB DB_USER=root DB_PASSWORD="$MYSQL_ROOT_PASSWORD" PORT=18098 \
PEY_BASE_URL=http://127.0.0.1:18099 PEY_API_KEY=contract \
PEY_WEBHOOK_SECRET="whsec_$(printf 'e2e-secret-e2e-secret-e2e' | base64)" TELEGRAM_BOT_TOKEN= \
SALES_EXPIRATION_MARGIN_SECONDS=2 SALES_EXPIRATION_POLL_INTERVAL=1000 DELIVERY_CONFIRMATION_TIMEOUT_SECONDS=5 \
java -jar target/*.jar > $LOG 2>&1 & API=$!
trap 'kill $API $PEY 2>/dev/null; rm -f $DIR/mode; my -e "DROP DATABASE IF EXISTS $CONTRACT_DB"' EXIT

until grep -qs "Started Main\|Application run failed" $LOG; do
    kill -0 $API 2>/dev/null || break
    read -r -t 1 <> <(:)
done
grep -q "Started Main" $LOG || { tail -n 30 $LOG; exit 1; }
python3 $DIR/contract.py
