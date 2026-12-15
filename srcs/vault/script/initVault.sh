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

vault kv put secret/db \
db_username="${POSTGRES_USER:-postgres}" \
db_password="${POSTGRES_PASSWORD:-postgres_pass}" \
database="${POSTGRES_DB:-transcendence_db}" \
jwt_password="${JWT_PASSWORD:-jwt_passssssssssssssssssssssssss}" \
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

vault policy write app-read-policy - <<EOF
path "secret/data/db" {
  capabilities = ["read"]
}
EOF

vault auth enable approle 2>/dev/null || true

vault write auth/approle/role/backend-role \
    token_policies="app-read-policy" \
    token_ttl=1h \
    token_max_ttl=4h \
    secret_id_ttl=24h \
    secret_id_num_uses=0

ROLE_ID=$(vault read -field=role_id auth/approle/role/backend-role/role-id)
SECRET_ID=$(vault write -field=secret_id -f auth/approle/role/backend-role/secret-id)

mkdir -p /vault/approle
echo "$ROLE_ID" > /vault/approle/role_id
echo "$SECRET_ID" > /vault/approle/secret_id
chmod 600 /vault/approle/*

wait $VAULT_PID

