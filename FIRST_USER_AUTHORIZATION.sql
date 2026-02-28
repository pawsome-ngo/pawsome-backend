-- ============================================================================
-- SQL QUERIES TO AUTHORIZE THE FIRST USER
-- ============================================================================
--
-- When a user signs up, they are added to the 'pending_users' table.
-- To authorize them, you need to:
-- 1. Create a User record in the 'users' table
-- 2. Create a Credentials record linking the User to the username
-- 3. Assign roles to the user via 'user_roles' table
-- 4. Delete the PendingUser record
--
-- ============================================================================

-- STEP 0: Make sure roles exist
-- ============================================================================
-- Insert default roles (run this first time only)
INSERT IGNORE INTO roles (name) VALUES
('MEMBER'),
('RESCUE_CAPTAIN'),
('INVENTORY_MANAGER'),
('ADMIN'),
('SUPER_ADMIN');

-- Verify roles were created
SELECT * FROM roles;

-- ============================================================================
-- STEP 1: Get the pending user details
-- ============================================================================
-- First, check your pending users:
SELECT id, username, first_name, last_name, phone_number, address,
       motivation, has_vehicle, vehicle_type, can_provide_shelter,
       has_medicine_box, latitude, longitude, experience_level, signed_up_at
FROM pending_users;

-- ============================================================================
-- STEP 2: Authorize the first/specific user
-- ============================================================================
-- Replace the VALUES below with your actual pending user data
-- Get the correct values from the query above

-- 2.1: Create the User record
INSERT INTO users (
    first_name,
    last_name,
    phone_number,
    address,
    motivation,
    has_vehicle,
    vehicle_type,
    can_provide_shelter,
    has_medicine_box,
    latitude,
    longitude,
    experience_level,
    position,
    availability_status,
    joined_since
) VALUES (
    'John',                    -- Replace with first_name from pending_users
    'Doe',                     -- Replace with last_name from pending_users
    '1234567890',              -- Replace with phone_number from pending_users
    'Some Address',            -- Replace with address from pending_users
    'I want to help animals',  -- Replace with motivation from pending_users
    true,                      -- Replace with has_vehicle from pending_users
    'Car',                     -- Replace with vehicle_type from pending_users (can be NULL)
    false,                     -- Replace with can_provide_shelter from pending_users
    true,                      -- Replace with has_medicine_box from pending_users
    28.7041,                   -- Replace with latitude from pending_users
    77.1025,                   -- Replace with longitude from pending_users
    'Beginner',                -- Replace with experience_level from pending_users
    'MEMBER',                  -- Position (MEMBER is default)
    'Unavailable',             -- Availability Status (Unavailable is default)
    NOW()                      -- Joined Since
);

-- Get the ID of the newly created user (use this for next step)
SET @user_id = LAST_INSERT_ID();
SELECT @user_id AS new_user_id;

-- ============================================================================
-- STEP 3: Create Credentials record
-- ============================================================================
-- 2.2: Get the pending user's username and password hash
-- This is needed for the next step
SELECT id, username, password_hash FROM pending_users
WHERE username = 'your_username_here';  -- Replace with actual username

-- 2.3: Create the Credentials record
INSERT INTO credentials (user_id, username, password_hash)
VALUES (
    @user_id,                          -- User ID from previous insert
    'john_doe',                         -- Replace with username from pending_users
    '$2a$10$...'                        -- Replace with password_hash from pending_users
);

-- Verify credentials were created
SELECT * FROM credentials WHERE user_id = @user_id;

-- ============================================================================
-- STEP 4: Assign Roles to the User
-- ============================================================================
-- 3.1: Get role IDs
SELECT id, name FROM roles;

-- 3.2: Assign MEMBER role (basic role for all users)
INSERT INTO user_roles (user_id, role_id)
VALUES (@user_id, (SELECT id FROM roles WHERE name = 'MEMBER'));

-- 3.3: (OPTIONAL) Assign ADMIN role if you want admin privileges
-- Uncomment this if you want to make the user an admin:
-- INSERT INTO user_roles (user_id, role_id)
-- VALUES (@user_id, (SELECT id FROM roles WHERE name = 'ADMIN'));

-- Verify user roles were assigned
SELECT ur.id, ur.user_id, r.name as role_name
FROM user_roles ur
JOIN roles r ON ur.role_id = r.id
WHERE ur.user_id = @user_id;

-- ============================================================================
-- STEP 5: Delete the PendingUser record
-- ============================================================================
-- 4.1: Delete from pending_users (use the pending user ID, not the new user ID)
DELETE FROM pending_users
WHERE id = 1;  -- Replace with actual pending_users ID

-- Verify it's deleted
SELECT COUNT(*) as remaining_pending_users FROM pending_users;

-- ============================================================================
-- COMPLETE EXAMPLE - COPY & PASTE READY
-- ============================================================================
-- This example assumes:
-- - Pending user ID: 1
-- - Username: testuser
-- - First Name: Test
-- - Last Name: User
-- - Phone: 9876543210
-- - Password hash: (from pending_users table)

/*
-- 1. Create roles (first time only)
INSERT IGNORE INTO roles (name) VALUES
('MEMBER'), ('RESCUE_CAPTAIN'), ('INVENTORY_MANAGER'), ('ADMIN'), ('SUPER_ADMIN');

-- 2. Get pending user details
SELECT * FROM pending_users WHERE id = 1;

-- 3. Store the pending user data
SET @pending_id = 1;
SET @username = 'testuser';
SET @password_hash = '$2a$10$...'; -- Copy from pending_users
SET @first_name = 'Test';
SET @last_name = 'User';
SET @phone = '9876543210';
SET @address = 'Some Address';
SET @motivation = 'I want to help';
SET @has_vehicle = true;
SET @vehicle_type = 'Car';
SET @can_provide_shelter = false;
SET @has_medicine_box = true;
SET @latitude = 28.7041;
SET @longitude = 77.1025;
SET @experience_level = 'Beginner';

-- 4. Create User record
INSERT INTO users (
    first_name, last_name, phone_number, address, motivation,
    has_vehicle, vehicle_type, can_provide_shelter, has_medicine_box,
    latitude, longitude, experience_level, position, availability_status, joined_since
) VALUES (
    @first_name, @last_name, @phone, @address, @motivation,
    @has_vehicle, @vehicle_type, @can_provide_shelter, @has_medicine_box,
    @latitude, @longitude, @experience_level, 'MEMBER', 'Unavailable', NOW()
);

SET @user_id = LAST_INSERT_ID();

-- 5. Create Credentials record
INSERT INTO credentials (user_id, username, password_hash)
VALUES (@user_id, @username, @password_hash);

-- 6. Assign MEMBER role
INSERT INTO user_roles (user_id, role_id)
VALUES (@user_id, (SELECT id FROM roles WHERE name = 'MEMBER'));

-- 7. Delete pending user
DELETE FROM pending_users WHERE id = @pending_id;

-- 8. Verify
SELECT 'Users table' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'Credentials table', COUNT(*) FROM credentials
UNION ALL
SELECT 'User roles assigned', COUNT(*) FROM user_roles WHERE user_id = @user_id
UNION ALL
SELECT 'Pending users remaining', COUNT(*) FROM pending_users;
*/

-- ============================================================================
-- QUICK TEMPLATE FOR YOUR FIRST USER
-- ============================================================================
-- Instructions:
-- 1. Run the pending user query first
-- 2. Copy the values from the pending_users table
-- 3. Replace all the placeholders below with actual values
-- 4. Run the complete block

-- First, ensure roles exist:
INSERT IGNORE INTO roles (name) VALUES
('MEMBER'), ('RESCUE_CAPTAIN'), ('INVENTORY_MANAGER'), ('ADMIN'), ('SUPER_ADMIN');

-- Check pending users:
-- SELECT * FROM pending_users;

-- Then run this template (replace all [PLACEHOLDERS]):
/*
SET @pending_id = [PENDING_USER_ID];
SET @username = '[USERNAME]';
SET @password_hash = '[PASSWORD_HASH_FROM_PENDING_USERS]';
SET @first_name = '[FIRST_NAME]';
SET @last_name = '[LAST_NAME]';
SET @phone = '[PHONE_NUMBER]';
SET @address = '[ADDRESS]';
SET @motivation = '[MOTIVATION]';
SET @has_vehicle = [TRUE_OR_FALSE];
SET @vehicle_type = '[VEHICLE_TYPE_OR_NULL]';
SET @can_provide_shelter = [TRUE_OR_FALSE];
SET @has_medicine_box = [TRUE_OR_FALSE];
SET @latitude = [LATITUDE];
SET @longitude = [LONGITUDE];
SET @experience_level = '[EXPERIENCE_LEVEL]';

INSERT INTO users (first_name, last_name, phone_number, address, motivation, has_vehicle, vehicle_type, can_provide_shelter, has_medicine_box, latitude, longitude, experience_level, position, availability_status, joined_since)
VALUES (@first_name, @last_name, @phone, @address, @motivation, @has_vehicle, @vehicle_type, @can_provide_shelter, @has_medicine_box, @latitude, @longitude, @experience_level, 'MEMBER', 'Unavailable', NOW());

SET @user_id = LAST_INSERT_ID();

INSERT INTO credentials (user_id, username, password_hash) VALUES (@user_id, @username, @password_hash);

INSERT INTO user_roles (user_id, role_id) VALUES (@user_id, (SELECT id FROM roles WHERE name = 'MEMBER'));

DELETE FROM pending_users WHERE id = @pending_id;

SELECT 'Authorization Complete!' as status;
*/

