FROM mysql:8.0

ENV MYSQL_ROOT_PASSWORD=root
ENV MYSQL_DATABASE=rescue_connect_db
ENV MYSQL_USER=rescue_user
ENV MYSQL_PASSWORD=rescue_password

EXPOSE 3306

# Copy any SQL initialization scripts
COPY ./init.sql /docker-entrypoint-initdb.d/

HEALTHCHECK --interval=10s --timeout=5s --retries=5 \
  CMD mysqladmin ping -h localhost

