FROM owasp/modsecurity-crs:nginx-alpine

USER root

RUN mkdir -p /etc/nginx/conf

RUN apk add --no-cache curl

RUN openssl req -x509 -nodes -days 365 -out /etc/nginx/conf/server.crt \
    -keyout /etc/nginx/conf/server.key \
    -subj "/C=ES/ST=Andalusia/L=Malaga/O=42/OU=42/CN=trans.42.fr"

COPY exclusion.conf /etc/modsecurity/exclusion.conf

RUN echo "include /etc/modsecurity/exclusion.conf" >> /etc/modsecurity/includes.conf

COPY nginx.conf /etc/nginx/templates/conf.d/default.conf.template

EXPOSE 443

CMD ["nginx", "-g", "daemon off;"]
