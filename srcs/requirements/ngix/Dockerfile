FROM alpine:3.23

RUN	apk update && apk add --no-cache nginx openssl

RUN	mkdir -p /etc/conf.d/nginx/ssl /var/run/nginx

RUN openssl req -x509 -nodes -out /etc/conf.d/nginx/ssl/trans.crt -keyout /etc/conf.d/nginx/ssl/trans.key -subj "/C=ES/ST=Andalusia/L=Malaga/O=42/OU=42/CN=tu_trans.42.fr/UID=trans"

COPY nginx.conf /etc/nginx/http.d/default.conf

EXPOSE 443

CMD ["nginx", "-g", "daemon off;"]