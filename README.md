# Web System Personal Account Backend

Backend service for the **Web System Personal Account** project.

---

## Project Modules

```
web-system-personal-account-common
web-system-personal-account-auth
web-system-personal-account-profile
web-system-personal-account-services
web-system-personal-account-support
web-system-personal-account-billing
web-system-personal-account-jira
web-system-personal-account-transactions
web-system-personal-account-settings
web-system-personal-account-job-processor
web-system-personal-account-app
```

The **main Spring Boot application** is located in:

```
web-system-personal-account-app
```

---

## Tech Stack

- Java 21
- Spring Boot
- PostgreSQL
- Redis
- Flyway
- Maven
- Docker
- Docker Compose

---

## Requirements

Make sure the following tools are installed:

- Java 21
- Maven 3.9+
- Docker Desktop
- Docker Compose

Check installation:

```bash
java -version
mvn -v
docker -v
docker compose version
```

---

## Environment Configuration

Before running the application you must create a local environment configuration file:

```bash
cp .env.example .env
```

Full configuration reference:

```env
SPRING_PROFILES_ACTIVE=local
SPRING_FLYWAY_ENABLED=true

SERVER_PORT=8141

# Database
DB_HOST=postgres
DB_PORT=5432
DB_NAME=personal_account
DB_USER=postgres
DB_PASSWORD=postgres

# Redis
REDIS_HOST=redis
REDIS_PORT=6379

# Auth
OTP_TTL_SECONDS=60
SESSION_TTL_SECONDS=3600

# Telegram OTP Bot
TELEGRAM_BOT_API=

# SMTP (Email OTP)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_TITLE=Verification Code
SMTP_USERNAME=
SMTP_PASSWORD=
SMTP_CONNECTION_TIMEOUT_MS=5000
SMTP_TIMEOUT_MS=5000
SMTP_WRITE_TIMEOUT_MS=5000

# Billing Service
BILLING_URL=http://localhost:48080 (Local run)
BILLING_API_KEY=

# ── Jira ─────────────────────────────────────────────────
JIRA_BASE_URL=https://wspajira.atlassian.net
JIRA_EMAIL=
JIRA_API_TOKEN=
JIRA_PROJECT_KEY=

JIRA_ISSUE_TYPE_TECH=10003
JIRA_ISSUE_TYPE_TARIFF=10006
JIRA_ISSUE_TYPE_FINANCE=10004
JIRA_ISSUE_TYPE_OTHER=10005

# Outbox service
OUTBOX_JOB_ENABLED=true
OUTBOX_CRON="0/10 * * * * *"
```

### Billing Service

The application integrates with an external billing service.  
Before running the backend, make sure the billing service is up:

```bash
java -jar ./billing-service.jar --app.initial-commands-file-location=profiles.json
```

Billing API docs available at: http://localhost:48080/docs

Set the billing connection in your `.env`:

```env
BILLING_URL=http://localhost:48080
BILLING_API_KEY=9c53c9b3-6c05-45fc-89f8-28aee9c339da
```

> **Note:** If running the backend via Docker Compose, replace `localhost` with `host.docker.internal` in `BILLING_URL`:
> ```env
> BILLING_URL=http://host.docker.internal:48080
> ```

### Jira

The backend creates Jira issues via the **Cloud REST API v3**.

Set `JIRA_BASE_URL`, `JIRA_EMAIL`, `JIRA_API_TOKEN`, and `JIRA_PROJECT_KEY` in your `.env`.

---

## Running the Project

### Option 1 — Full Docker Run (Recommended)

Starts PostgreSQL, Redis, and the backend application:

```bash
docker compose up -d --build
```

Check running containers:

```bash
docker ps
```

Expected containers:

```
wspa-backend
wspa-postgres
wspa-redis
```

Stop containers:

```bash
docker compose down
```

---

### Option 2 — Running from IntelliJ IDEA + Docker Infrastructure

1. Open the project in **IntelliJ IDEA**

2. Add environment variables in Run Configuration:
   ```
   Run → Edit Configurations → Modify options → Environment variables
   ```
   Add all variables from your `.env` file.

3. Start only the infrastructure:
   ```bash
   docker compose up -d postgres redis
   ```

4. Start the billing service separately:
   ```bash
   java -jar ./billing-service.jar --app.initial-commands-file-location=profiles.json
   ```

5. Run **WebSystemPersonalAccountApplication**

---

## Useful Commands

### Redis

Enter the Redis container:

```bash
docker exec -it wspa-redis redis-cli
```

Redis key structure:

```
otp:996500100200:EMAIL
```

### PostgreSQL

Enter the PostgreSQL container:

```bash
docker exec -it wspa-postgres psql -U postgres
```

Connect to the database:

```sql
\c personal_account
```

Show tables:

```sql
\dt
```