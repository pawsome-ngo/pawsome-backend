-- Initialize the MySQL database for Pawsome Rescue
-- This file is automatically run when the Docker container starts

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS rescue_connect_db;

-- Use the database
USE rescue_connect_db;

-- You can add additional initialization SQL here
-- For example, create tables, insert default data, etc.

GRANT ALL PRIVILEGES ON rescue_connect_db.* TO 'rescue_user'@'%';
FLUSH PRIVILEGES;

