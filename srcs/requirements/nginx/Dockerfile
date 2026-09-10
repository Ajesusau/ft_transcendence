FROM owasp/modsecurity-crs:nginx-alpine

USER root

#RUN	mkdir -p /etc/conf.d/nginx/ssl /var/run/nginx

#RUN openssl req -x509 -nodes -out /etc/conf.d/nginx/ssl/trans.crt \
#    -keyout /etc/conf.d/nginx/ssl/trans.key \
#    -subj "/C=ES/ST=Andalusia/L=Malaga/O=42/OU=42/CN=tu_trans.42.fr/UID=trans"

#COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/templates/conf.d/default.conf.template

EXPOSE 443

CMD ["nginx", "-g", "daemon off;"]