# Automatic First User Initialization Guide

## Overview

When your Pawsome Rescue application starts for the first time, it automatically:

1. **Creates default roles** (MEMBER, RESCUE_CAPTAIN, INVENTORY_MANAGER, ADMIN, SUPER_ADMIN)
2. **Creates a default admin user** if no users exist in the database

This eliminates the need for manual SQL queries to authorize the first user!

## Default Admin User Credentials

When the application starts for the first time, a default admin user is automatically created:

| Field | Value |
|-------|-------|
| **Username** | `admin` |
| **Password** | `admin123` |
| **Role** | SUPER_ADMIN, ADMIN |
| **Phone** | 9999999999 |
| **Position** | FOUNDER |

## How It Works

The `DataInitializer` component implements Spring Boot's `CommandLineRunner` interface, which runs automatically when the application starts:

```java
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Override
    public void run(String... args) throws Exception {
        // 1. Creates default roles
        initializeRoles();
        
        // 2. Creates default admin user if none exist
        initializeDefaultAdminUser();
    }
}
```

## Step-by-Step Process

### 1. Start Your Application

```bash
mvn spring-boot:run
```

Or start it from your IDE (IntelliJ IDEA).

### 2. Check the Logs

Look for these log messages:

```
🚀 Initializing application data...
📋 Initializing roles...
✅ Role created: MEMBER
✅ Role created: RESCUE_CAPTAIN
✅ Role created: INVENTORY_MANAGER
✅ Role created: ADMIN
✅ Role created: SUPER_ADMIN
👤 Checking if default admin user needs to be created...
📝 Creating default admin user...
✅ Default admin user created with ID: 1
✅ Credentials created for admin user
⚠️  Default admin credentials - Username: admin, Password: admin123
⚠️  PLEASE CHANGE THE DEFAULT PASSWORD IMMEDIATELY!
✅ SUPER_ADMIN role assigned
✅ ADMIN role assigned
✅ Default admin user initialization completed successfully!
```

### 3. Login with Default Credentials

Use these credentials to login:
- **Username**: `admin`
- **Password**: `admin123`

## Security: Changing the Default Password

⚠️ **IMPORTANT**: The default password `admin123` is insecure and visible in logs!

### Change password in the application:

1. Login with default credentials
2. Use the change password endpoint/feature
3. Set a strong, unique password

### Or change it directly in the database:

```sql
-- Update the admin user's password in MySQL
UPDATE credentials 
SET password_hash = '[NEW_BCRYPT_HASH]'
WHERE username = 'admin';
```

To generate a bcrypt hash, you can use an online tool or create a small Java program:

```java
// Generate bcrypt hash
String plainPassword = "YourNewPassword123!";
PasswordEncoder encoder = new BCryptPasswordEncoder();
String hash = encoder.encode(plainPassword);
System.out.println(hash);
```

## What if Users Already Exist?

If the application detects that users already exist in the database, it **will not** create a default admin user.

```log
ℹ️  Users already exist. Skipping default admin user creation.
```

This prevents accidentally overwriting existing data.

## Manual User Authorization (No Longer Needed)

Previously, you needed to run SQL queries to authorize new users. This is **no longer necessary** because:

1. The first user (admin) is created automatically
2. The admin can then authorize other users through the application UI/API

## File Location

The initialization logic is in:
```
src/main/java/com/pawsome/rescue/auth/DataInitializer.java
```

## Customizing Default Admin User

If you want to change the default admin credentials, edit the `initializeDefaultAdminUser()` method:

```java
private void initializeDefaultAdminUser() {
    // ...
    adminUser.setFirstName("YourName");
    adminUser.setLastName("YourLastName");
    adminUser.setPhoneNumber("9999999999"); // Change this
    
    credentials.setUsername("yourusername");  // Change this
    credentials.setPasswordHash(passwordEncoder.encode("yourpassword")); // Change this
    // ...
}
```

Then rebuild and restart the application.

## Troubleshooting

### Error: "Role not found"

**Cause**: The roles weren't created properly.

**Solution**: Check the logs. If roles failed to create, manually insert them:

```sql
INSERT IGNORE INTO roles (name) VALUES 
('MEMBER'), ('RESCUE_CAPTAIN'), ('INVENTORY_MANAGER'), ('ADMIN'), ('SUPER_ADMIN');
```

### Error: "User already exists"

**Cause**: A user with ID=1 already exists in the database.

**Solution**: The DataInitializer will skip creation if users exist. Either:
1. Delete all data: `docker-compose down -v`
2. Or use the admin user that already exists

### Admin user not created

**Cause**: Users already exist in the database.

**Solution**: The logic intentionally skips creation if users exist. Use existing users to login.

## Related Documentation

- `DOCKER_SETUP.md` - Setting up MySQL Docker container
- `MYSQL_WORKBENCH_SETUP.md` - Connecting to the database
- `FIRST_USER_AUTHORIZATION.sql` - Old manual method (no longer needed)

## Summary

✅ **You no longer need to run manual SQL queries!**

The application handles everything automatically:
1. Create roles ✅
2. Create first admin user ✅
3. Assign roles ✅
4. Log credentials ✅

Just start the application, check the logs, and login with the default credentials. Change the password immediately for security!

---

**Created with ❤️ for Pawsome Rescue**

