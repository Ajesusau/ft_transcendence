#!/bin/sh
set -e

# Unseal keys stored in a SEPARATE volume (isolated from vault data)

KEY_FILE="/vault/keys/keys.json"


#init vault and disown

vault server -config=/vault/config/vault.hcl &
VAULT_PID=$!

# wait vault port

until vault status > /dev/null 2>&1 || [ $? -eq 2 ]; do
	sleep 1
done

INITIALIZED=$(vault status -format=json 2>/dev/null | jq -r '.initialized')

if [ "$INITIALIZED" = "false" ]; then
	vault operator init -key-shares=1 -key-threshold=1 -format=json > "$KEY_FILE"
	chmod 600 "$KEY_FILE"
fi

SEALED=$(vault status -format=json 2>/dev/null | jq -r '.sealed')

if [ "$SEALED" = "true" ]; then
	UNSEAL_KEY=$(jq -r '.unseal_keys_b64[0]' "$KEY_FILE")
	vault operator unseal "$UNSEAL_KEY" > /dev/null
fi

APP_TOKEN="${VAULT_TOKEN}"
ROOT_TOKEN=$(jq -r '.root_token' "$KEY_FILE")
export VAULT_TOKEN="$ROOT_TOKEN"

if [ -n "$APP_TOKEN" ]; then
    vault token create -id="${APP_TOKEN}" > /dev/null 2>&1 || true
fi

if ! vault secrets list -format=json | jq -e '."secret/"' > /dev/null 2>&1; then
	vault secrets enable -path=secret kv-v2
fi

vault kv put secret/db \
db_username="${POSTGRES_USER:-postgres}" \
db_password="${POSTGRES_PASSWORD:-postgres_pass}" \
database="${POSTGRES_DB:-transcendence_db}" \
jwt_password="${JWT_PASSWORD:-jwt_passssssssssssssssssssssssss}"

wait $VAULT_PID

