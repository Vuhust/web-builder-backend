# Site Builder Backend

Spring Boot API for the site-builder frontend ([web-builder-frontend](https://github.com/Vuhust/web-builder-frontend)).

## Stack

- Java 21
- Spring Boot 4.0.7
- Spring Data JPA + Liquibase
- H2 file-backed (dev) → swap to Postgres for production

## Requirements

- Java 21+ (Maven wrapper included — no global Maven needed)

## Setup

```bash
cp .env.example .env
```

Fill optional Shopee / TikTok keys in `.env` if you use marketplace import.

## Start

```bash
./mvnw spring-boot:run
```

- Health: http://localhost:8080/api/health  
- H2 console: http://localhost:8080/h2-console  
  - JDBC URL: `jdbc:h2:file:./data/sitebuilder`  
  - User: `sa` / (empty password)

CORS allows `http://localhost:3000` by default. Run the **frontend** repo separately after this API is up.

Data is stored under `./data/` and survives restarts.

> Maven uses `.mvn/settings.xml` (Maven Central) so corporate Nexus mirrors do not block downloads.
