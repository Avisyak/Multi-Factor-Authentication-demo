# PostgreSQL Database Setup Guide

This guide covers three methods to set up PostgreSQL for the MFA Demo project.

---

## Method 1: Docker Compose (Recommended for Development)

### Prerequisites
- Docker and Docker Compose installed

### Steps

1. **Start PostgreSQL container:**
```bash
docker-compose up -d postgres
```

2. **Verify it's running:**
```bash
docker-compose ps
```

3. **Check logs:**
```bash
docker-compose logs postgres
```

4. **Connection Details:**
- **Host:** `localhost`
- **Port:** `5432`
- **Database:** `mfa_demo_db`
- **Username:** `mfa_user`
- **Password:** `mfa_password`

5. **Optional: Start pgAdmin for GUI management:**
```bash
docker-compose up -d pgadmin
```
Access at http://localhost:5050
- Email: `admin@mfa-demo.local`
- Password: `admin`

### Useful Commands

```bash
# Stop containers
docker-compose down

# Stop and remove volumes (clean slate)
docker-compose down -v

# View logs
docker-compose logs -f postgres

# Access PostgreSQL CLI
docker-compose exec postgres psql -U mfa_user -d mfa_demo_db
```

---

## Method 2: Manual PostgreSQL Installation

### On Ubuntu/Debian

```bash
# Install PostgreSQL
sudo apt update
sudo apt install postgresql postgresql-contrib

# Start PostgreSQL service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Switch to postgres user
sudo -i -u postgres

# Run setup script
psql -f /path/to/mfa-demo/setup-database.sql

# Exit postgres user
exit
```

### On macOS

```bash
# Install via Homebrew
brew install postgresql@15

# Start PostgreSQL
brew services start postgresql@15

# Run setup script
psql -U postgres -f setup-database.sql
```

### On Windows

1. Download PostgreSQL from https://www.postgresql.org/download/windows/
2. Run the installer
3. Open SQL Shell (psql)
4. Execute the setup script:
```sql
\i C:/path/to/mfa-demo/setup-database.sql
```

---

## Method 3: Cloud PostgreSQL (Production)

For production, use managed PostgreSQL services:

### AWS RDS PostgreSQL

1. Create RDS PostgreSQL instance
2. Update `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-rds-endpoint:5432/mfa_demo_db
    username: your_username
    password: ${DB_PASSWORD}  # Use environment variable
```

### Azure Database for PostgreSQL

```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-server.postgres.database.azure.com:5432/mfa_demo_db
    username: your_username@your-server
    password: ${DB_PASSWORD}
```

### Google Cloud SQL

```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-instance-ip:5432/mfa_demo_db
    username: your_username
    password: ${DB_PASSWORD}
```

---

## Verify Database Setup

### 1. Check connection from command line:

```bash
# Docker
docker-compose exec postgres psql -U mfa_user -d mfa_demo_db

# Local installation
psql -U mfa_user -d mfa_demo_db -h localhost
```

### 2. List databases:
```sql
\l
```

### 3. Connect to database:
```sql
\c mfa_demo_db
```

### 4. List tables (after running Spring Boot):
```sql
\dt
```

You should see: `users`, `refresh_tokens`, `audit_logs`

### 5. Check user permissions:
```sql
\du
```

---

## Configure Application

### Default (PostgreSQL)
Uses `application.yml` - connects to PostgreSQL on localhost:5432

```bash
mvn spring-boot:run
```

### Development Profile (H2 in-memory)
Uses `application-dev.yml` - no PostgreSQL needed

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

or

```bash
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

### Environment Variables (Production)

Override database settings via environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://production-host:5432/mfa_db
export SPRING_DATASOURCE_USERNAME=prod_user
export SPRING_DATASOURCE_PASSWORD=secure_password

mvn spring-boot:run
```

---

## Troubleshooting

### Connection Refused

**Problem:** `Connection refused: localhost:5432`

**Solutions:**
1. Check PostgreSQL is running:
   ```bash
   # Docker
   docker-compose ps
   
   # Linux
   sudo systemctl status postgresql
   
   # macOS
   brew services list
   ```

2. Check port availability:
   ```bash
   lsof -i :5432
   ```

### Authentication Failed

**Problem:** `password authentication failed for user "mfa_user"`

**Solutions:**
1. Re-run setup script:
   ```bash
   psql -U postgres -f setup-database.sql
   ```

2. Check pg_hba.conf allows password authentication

3. For Docker, recreate containers:
   ```bash
   docker-compose down -v
   docker-compose up -d
   ```

### Database Does Not Exist

**Problem:** `database "mfa_demo_db" does not exist`

**Solution:**
```bash
# Run setup script
psql -U postgres -f setup-database.sql

# Or create manually
createdb -U mfa_user mfa_demo_db
```

### Tables Not Created

**Problem:** Application starts but no tables in database

**Cause:** Hibernate not creating tables

**Solutions:**
1. Check `application.yml`:
   ```yaml
   spring:
     jpa:
       hibernate:
         ddl-auto: update  # Should be 'update' not 'none'
   ```

2. Check logs for JPA errors:
   ```bash
   mvn spring-boot:run | grep -i hibernate
   ```

3. Create tables manually (if needed):
   ```sql
   -- Connect to database
   \c mfa_demo_db
   
   -- Check if tables exist
   \dt
   ```

---

## Data Migration (Optional)

### Export data from H2 to PostgreSQL

1. Run application with H2 profile
2. Export data:
```bash
# Add to pom.xml for H2 console access in dev profile
# Then access: http://localhost:8080/h2-console
# Run: SCRIPT TO 'backup.sql'
```

3. Import to PostgreSQL:
```bash
psql -U mfa_user -d mfa_demo_db -f backup.sql
```

---

## Security Best Practices

### For Production:

1. **Use strong passwords:**
   ```bash
   # Generate secure password
   openssl rand -base64 32
   ```

2. **Store credentials in environment variables:**
   ```yaml
   spring:
     datasource:
       username: ${DB_USERNAME}
       password: ${DB_PASSWORD}
   ```

3. **Use SSL connections:**
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://host:5432/db?ssl=true&sslmode=require
   ```

4. **Restrict database user permissions:**
   ```sql
   REVOKE ALL ON DATABASE mfa_demo_db FROM PUBLIC;
   GRANT CONNECT ON DATABASE mfa_demo_db TO mfa_user;
   ```

5. **Enable connection pooling (already configured):**
   ```yaml
   spring:
     datasource:
       hikari:
         maximum-pool-size: 10
         minimum-idle: 5
   ```

---

## Next Steps

After setting up the database:

1. ✅ Database is running
2. ✅ User and database are created
3. ✅ Application can connect
4. ▶️ **Start the application:** `mvn spring-boot:run`
5. ▶️ **Test with Postman:** Import `MFA-Demo-Postman-Collection.json`
6. ▶️ **Verify tables:** Check that Hibernate created all tables

---

## Quick Reference

| Task | Command |
|------|---------|
| Start (Docker) | `docker-compose up -d postgres` |
| Stop (Docker) | `docker-compose down` |
| Logs (Docker) | `docker-compose logs -f postgres` |
| Connect (Docker) | `docker-compose exec postgres psql -U mfa_user -d mfa_demo_db` |
| Connect (Local) | `psql -U mfa_user -d mfa_demo_db -h localhost` |
| List databases | `\l` |
| List tables | `\dt` |
| Describe table | `\d table_name` |
| Run with H2 (dev) | `mvn spring-boot:run -Dspring-boot.run.profiles=dev` |
| Run with PostgreSQL | `mvn spring-boot:run` |
