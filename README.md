# Web System Personal Account Backend

Backend service for the **Web System Personal Account** project.
### Project Modules

The project consists of several Maven modules:

```
web-system-personal-account-common
web-system-personal-account-auth
web-system-personal-account-profile
web-system-personal-account-services
web-system-personal-account-support
web-system-personal-account-billing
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

## Environment Configuration

Before running the application you must create a local environment configuration file.

```bash
cp .env.example .env
```

Example configuration:

```env
SPRING_PROFILES_ACTIVE=local
SPRING_FLYWAY_ENABLED=true

SERVER_PORT=8141

DB_HOST=postgres
DB_PORT=5432
DB_NAME=personal_account
DB_USER=postgres
DB_PASSWORD=postgres

REDIS_HOST=redis
REDIS_PORT=6379

OTP_TTL_SECONDS=60
SESSION_TTL_SECONDS=3600
TELEGRAM_BOT_API=

SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_TITLE=Verification Code
SMTP_USERNAME=
SMTP_PASSWORD=
SMTP_CONNECTION_TIMEOUT_MS=5000
SMTP_TIMEOUT_MS=5000
SMTP_WRITE_TIMEOUT_MS=5000
```

## Running the Project
### Option 1 — Full Docker Run **(Recommended)**

- This option starts:
- PostgreSQL
- Redis

Backend application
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
```
docker compose down
```

### Option 2 — Running from IntelliJ IDEA + Docker Infrastructure

1. Open the project in **IntelliJ IDEA**

2. Add Environment Variables in Run Configuration

In IntelliJ:

```
Run → Edit Configurations → Modify options → Environment variables
```

3. Add variables from the `.env` file.

4. Start infrastructure only:
```
docker compose up -d postgres redis
```

5. Run **WebSystemPersonalAccountApplication** 

## Useful Docker Commands for our project

#### Enter the Redis container:

```bash
docker exec -it wspa-redis redis-cli
```
Redis key structure:

```
otp:996500100200:EMAIL
```


#### Enter the PostgreSQL container:

```bash
docker exec -it wspa-postgres psql -U postgres
```

Psql connect to database:

```
\c personal_account
```

Show tables:

```
\dt
```