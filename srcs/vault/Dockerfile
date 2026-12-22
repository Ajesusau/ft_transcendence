FROM hashicorp/vault:latest

USER root

RUN apk add --no-cache jq bash

  RUN mkdir -p /vault/file /vault/config /vault/logs /vault/scripts /vault/keys \
      /vault/approle/user-service \
      /vault/approle/social-service \
      /vault/approle/tournament-service \
      /vault/approle/websockets-service && \
      chown -R vault:vault /vault

COPY config/conf.hcl /vault/config/vault.hcl
COPY script/initVault.sh /vault/scripts/initVault.sh

RUN chmod +x /vault/scripts/initVault.sh

EXPOSE 8200

USER vault

CMD ["/vault/scripts/initVault.sh"]
