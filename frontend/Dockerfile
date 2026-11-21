FROM nginx:1.27-alpine
COPY . /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY cloudflare-realip.inc /etc/nginx/conf.d/cloudflare-realip.inc
# Arquivos de build/config não devem ficar publicados no site
RUN rm -f /usr/share/nginx/html/Dockerfile /usr/share/nginx/html/.dockerignore \
          /usr/share/nginx/html/nginx.conf /usr/share/nginx/html/cloudflare-realip.inc
EXPOSE 80
