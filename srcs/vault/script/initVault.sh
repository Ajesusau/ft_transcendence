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

ROOT_TOKEN=$(jq -r '.root_token' "$KEY_FILE")
export VAULT_TOKEN="$ROOT_TOKEN"


if ! vault secrets list -format=json | jq -e '."secret/"' > /dev/null 2>&1; then
	vault secrets enable -path=secret kv-v2
fi

vault kv put secret/user-service \
	db_username="${POSTGRES_USER:-postgres}" \
	db_password="${POSTGRES_PASSWORD:-postgres_pass}" \
	database="${POSTGRES_DB:-transcendence_db}" \
	jwt_password="${JWT_PASSWORD:-jwt_passssssssssssssssssssssssss}" \
	redis_password="${REDIS_PASSWORD:-redis_pass}" \
	encrypter_password="${ENCRYPTER_PASSWORD:-encrypter_password}" \
	encrypter_salthex="${ENCRYPTER_SALTHEX:-5c0744940b5c369b}" \
	intra42_uid="${INTRA42_UID:-u-s4t2ud-1234567890}" \
	intra42_secret="${INTRA42_SECRET:-u-s4t2ud-1234567890}" \
	intra42_redirect="${INTRA42_REDIRECT:-https://localhost/redirect}" \
	email_sender_username="${EMAIL_SENDER_USERNAME:-mail@mail.com}" \
	email_sender_password="${EMAIL_SENDER_PASSWORD:-email_pass}" \
	app_name="${APP_NAME:-Transcendencitos}" \
	app_url="${APP_URL:-https://localhost}" \
	admin_email="${ADMIN_EMAIL:-admin@localhost}" \
	admin_username="${ADMIN_USERNAME:-admin}" \
	admin_password="${ADMIN_PASSWORD:-admin_pass}" \
	admin_name="${ADMIN_NAME:-Admin}"

vault kv put secret/social-service \
	db_username="${POSTGRES_USER:-postgres}" \
	db_password="${POSTGRES_PASSWORD:-postgres_pass}" \
	database="${POSTGRES_DB:-transcendence_db}" \
	jwt_password="${JWT_PASSWORD:-jwt_passssssssssssssssssssssssss}" \
	redis_password="${REDIS_PASSWORD:-redis_pass}"

vault kv put secret/tournament-service \
	db_username="${POSTGRES_USER:-postgres}" \
	db_password="${POSTGRES_PASSWORD:-postgres_pass}" \
	database="${POSTGRES_DB:-transcendence_db}" \
	jwt_password="${JWT_PASSWORD:-jwt_passssssssssssssssssssssssss}" \
	redis_password="${REDIS_PASSWORD:-redis_pass}"

vault kv put secret/websockets-service \
	db_username="${POSTGRES_USER:-postgres}" \
	db_password="${POSTGRES_PASSWORD:-postgres_pass}" \
	database="${POSTGRES_DB:-transcendence_db}" \
	jwt_password="${JWT_PASSWORD:-jwt_passssssssssssssssssssssssss}" \
	redis_password="${REDIS_PASSWORD:-redis_pass}" \
	app_url="${APP_URL:-https://localhost}"

vault auth enable approle 2>/dev/null || true

for service in user-service social-service tournament-service websockets-service; do
	vault policy write "${service}-policy" - <<EOF
path "secret/data/${service}" {
  capabilities = ["read"]
}
EOF

	vault write "auth/approle/role/${service}-role" \
		token_policies="${service}-policy" \
		token_ttl=1h \
		token_max_ttl=4h \
		secret_id_ttl=0 \
		secret_id_num_uses=0

	ROLE_ID=$(vault read -field=role_id "auth/approle/role/${service}-role/role-id")
	SECRET_ID=$(vault write -field=secret_id -f "auth/approle/role/${service}-role/secret-id")

	mkdir -p "/vault/approle/${service}"
	printf '%s\n' "$SECRET_ID" > "/vault/approle/${service}/secret_id"
	chmod 600 "/vault/approle/${service}/secret_id"
	printf '%s\n' "$ROLE_ID" > "/vault/approle/${service}/role_id"
	chmod 600 "/vault/approle/${service}/role_id"
done

wait $VAULT_PID

