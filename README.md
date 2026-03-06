# Web System Personal Account Backend

Backend for the **Web System Personal Account** project.

## Tech stack

- Java 21
- Spring Boot
- PostgreSQL
- Redis
- Flyway
- Docker / Docker Compose

## Getting started

### Local run

1. Create a local `.env` file based on `.env.example`
2. Start local infrastructure
3. Run the application

Example:

```bash
cp .env.example .env
docker compose up -d
mvn clean spring-boot:run
```

## Local run policy

Local run of the application is allowed only with local infrastructure.

During local development the application must use:

- local PostgreSQL
- local Redis
- environment variables defined in a local .env file created from .env.example

It is strictly forbidden to:

- connect to production databases
- connect to production Redis instances
- use production endpoints
- use production credentials
- store production credentials in the repository

All sensitive configuration parameters (DB_URL, DB_USER, DB_PASSWORD, REDIS_HOST, REDIS_PASSWORD, tokens, etc.) must be provided only through environment variables.

The .env file must never be committed to the repository.  
A safe configuration template is provided in .env.example