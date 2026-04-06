-- ============================================================================
-- PostgreSQL Database Setup for MFA Demo
-- ============================================================================
-- 
-- Run this script as the PostgreSQL superuser (postgres) to create:
--   1. A dedicated database
--   2. A dedicated user with appropriate permissions
--
-- Usage:
--   psql -U postgres -f setup-database.sql
-- ============================================================================

-- Drop existing database and user if they exist (for clean setup)
DROP DATABASE IF EXISTS mfa_demo_db;
DROP USER IF EXISTS mfa_user;

-- Create the user
CREATE USER mfa_user WITH PASSWORD 'mfa_password';

-- Create the database
CREATE DATABASE mfa_demo_db
    WITH 
    OWNER = mfa_user
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.UTF-8'
    LC_CTYPE = 'en_US.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Grant all privileges on the database to the user
GRANT ALL PRIVILEGES ON DATABASE mfa_demo_db TO mfa_user;

-- Connect to the new database
\c mfa_demo_db

-- Grant schema privileges
GRANT ALL ON SCHEMA public TO mfa_user;

-- Grant default privileges for future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA public 
    GRANT ALL ON TABLES TO mfa_user;

ALTER DEFAULT PRIVILEGES IN SCHEMA public 
    GRANT ALL ON SEQUENCES TO mfa_user;

-- Display confirmation
SELECT 'Database setup completed successfully!' AS status;
SELECT version();
