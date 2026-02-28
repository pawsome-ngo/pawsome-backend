# Docker Setup Guide for Pawsome Rescue

This guide explains how to set up and run MySQL using Docker for the Pawsome Rescue application.

## Prerequisites

- Docker installed on your system
- Docker Compose installed (usually comes with Docker Desktop)

## Quick Start

### 1. Start the MySQL Container

Run the following command from the project root directory:

```bash
docker-compose up -d
```

This will:
- Create and start a MySQL 8.0 container
- Set up the `rescue_connect_db` database
- Create a user `rescue_user` with password `rescue_password`
- Mount a persistent volume for data
- Set up a health check to ensure the container is running

### 2. Verify the Container is Running

```bash
docker-compose ps
```

You should see the `pawsome-rescue-mysql` container in the "Up" state.

### 3. Connect Your Spring Boot Application

The application is already configured to connect to the MySQL container. The connection details in `application.properties` are:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rescue_connect_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
```

Start your Spring Boot application normally, and it will automatically connect to the MySQL database.

## Useful Docker Commands

### View Logs
```bash
docker-compose logs -f mysql
```

### Access MySQL Shell
```bash
docker exec -it pawsome-rescue-mysql mysql -u root -p
```
When prompted, enter the password: `root`

### Stop the Container
```bash
docker-compose down
```

### Remove the Container and Its Data
```bash
docker-compose down -v
```

### Restart the Container
```bash
docker-compose restart
```

## Environment Variables

The following environment variables are configured in `docker-compose.yml`:

| Variable | Value |
|----------|-------|
| MYSQL_ROOT_PASSWORD | root |
| MYSQL_DATABASE | rescue_connect_db |
| MYSQL_USER | rescue_user |
| MYSQL_PASSWORD | rescue_password |

## Persistent Data

Database data is stored in the `mysql_data` Docker volume. This means:
- Data persists even if you stop/restart the container
- To completely remove data, use: `docker-compose down -v`

## Troubleshooting

### Port Already in Use
If port 3306 is already in use, modify the port mapping in `docker-compose.yml`:
```yaml
ports:
  - "3307:3306"  # Map to a different port
```

### Connection Refused
1. Ensure the container is running: `docker-compose ps`
2. Check logs: `docker-compose logs mysql`
3. Wait a few seconds for the container to fully initialize

### Health Check Failed
The health check retries 10 times. If it keeps failing, check the logs:
```bash
docker-compose logs mysql
```

## Network Configuration

The MySQL container is connected to the `pawsome-network` Docker network, allowing other services to communicate with it if needed in the future.

## Spring Boot Configuration

If you need to modify the database connection settings, edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rescue_connect_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

The `ddl-auto=update` setting means Hibernate will automatically create or update tables based on your entity definitions.

