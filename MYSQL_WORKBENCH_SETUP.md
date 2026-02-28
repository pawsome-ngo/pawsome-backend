# MySQL Workbench Connection Guide

This guide explains how to connect MySQL Workbench to your Docker MySQL container.

## Prerequisites

1. MySQL Workbench installed on your system
2. Docker MySQL container running
3. The Docker container must be started: `docker-compose up -d`

## Step-by-Step Connection Guide

### Step 1: Open MySQL Workbench

Launch MySQL Workbench on your system.

### Step 2: Create a New Connection

1. Click on the **"+"** icon next to "MySQL Connections" in the home screen
2. Or go to **Database** → **Manage Connections** → **New**

### Step 3: Configure Connection Settings

Fill in the following details in the connection dialog:

| Field | Value |
|-------|-------|
| **Connection Name** | `Pawsome Rescue Docker` (or any name you prefer) |
| **Connection Method** | `Standard (TCP/IP)` |
| **Hostname** | `localhost` or `127.0.0.1` |
| **Port** | `3306` |
| **Username** | `root` |
| **Password** | `root` (check "Store in vault" for convenience) |

### Step 4: Test the Connection

1. Click the **"Test Connection"** button
2. You should see a success message: "Successfully made the MySQL connection"

### Step 5: Save the Connection

Click **OK** to save the connection.

### Step 6: Connect to the Database

Double-click on the saved connection to open it.

## Connection Details for Reference

```
Hostname: localhost
Port: 3306
Username: root
Password: root
Default Database: rescue_connect_db
```

## Quick Verification

Once connected, you should see:
- **Databases** section showing `rescue_connect_db`
- **System databases** like `information_schema`, `mysql`, etc.

## Useful MySQL Workbench Operations

### View Existing Databases
```sql
SHOW DATABASES;
```

### View Tables in rescue_connect_db
```sql
USE rescue_connect_db;
SHOW TABLES;
```

### View Database Structure
```sql
DESCRIBE table_name;
```

### Create Sample Data
Execute any SQL queries you need within the Workbench interface.

## Troubleshooting Connection Issues

### Error: "Cannot connect to MySQL server on 'localhost'"

**Causes and Solutions:**

1. **Docker container not running**
   - Check status: `docker-compose ps`
   - Start container: `docker-compose up -d`

2. **Firewall blocking port 3306**
   - Allow port 3306 in Windows Firewall
   - Or configure Docker to use a different port in `docker-compose.yml`

3. **Wrong credentials**
   - Verify you're using the correct username and password
   - Default: `root` / `root`

4. **Port already in use**
   - If MySQL is running locally and using port 3306, modify `docker-compose.yml`:
   ```yaml
   ports:
     - "3307:3306"  # Change to 3307
   ```
   - Then restart: `docker-compose restart`

### Error: "Access denied for user 'root'@'localhost'"

- Verify the password is correct
- Ensure you're using the root user
- Check `docker-compose.yml` for correct environment variables

## Alternative Connection Methods

### Via Command Line (if needed)

Open PowerShell/Command Prompt and run:

```bash
docker exec -it pawsome-rescue-mysql mysql -u root -p
```

When prompted, enter password: `root`

### Using Docker Compose Port Mapping

The Docker Compose configuration exposes MySQL on:
- **Host**: localhost
- **Port**: 3306
- **Network**: Available to host machine and Docker services

## Managing the Docker Container from Workbench

While connected, you can:
- Create and manage databases
- Create and modify tables
- Run SQL queries
- Manage users and permissions
- Export/import data

## Notes

- Your data persists in the `mysql_data` Docker volume
- Changes made in Workbench are automatically saved to the container
- If you stop the container (`docker-compose down`), data is preserved
- Use `docker-compose down -v` to delete all data

## Next Steps

1. Connect to the database using these instructions
2. Explore the `rescue_connect_db` database
3. View the tables created by your Spring Boot application (via Hibernate)
4. Use Workbench to design, query, and manage your database

---

**Need help?** Refer to the main `DOCKER_SETUP.md` file for additional Docker commands and troubleshooting.

