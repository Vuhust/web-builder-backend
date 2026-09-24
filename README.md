# Site Builder Backend

Spring Boot API for the site-builder frontend (separate repo later).

## Stack

- Java 21
- Spring Boot 4.0.7
- Spring Data JPA
- Liquibase migrations
- H2 file-backed (dev, `./data/sitebuilder`) → swap to Postgres for production

## Schema (Liquibase)

| Table | Purpose |
|-------|---------|
| `users` | SSO users (`ADMIN` / `CUSTOMER`) |
| `site_templates` | Free public templates + `snapshot_pages` JSON |
| `sites` | Customer sites |
| `pages` | Pages per site (Puck JSON in `data`) |
| `media_files` | S3 object metadata |

No `orders` table.

## Run

```bash
cd backend
./mvnw spring-boot:run
```

- API: http://localhost:8080/api/health  
- H2 console: http://localhost:8080/h2-console  
  - JDBC URL: `jdbc:h2:file:./data/sitebuilder`  
  - User: `sa` / (empty password)

Data is stored under `backend/data/` and survives restarts.

> Maven uses `.mvn/settings.xml` (Maven Central) so corporate Nexus mirrors do not block Spring Boot downloads.

## Next

1. SSO (OAuth2 Resource Server / OIDC)
2. REST controllers for sites / pages / templates / media
3. S3 upload service
4. Replace H2 with Postgres (`spring.datasource.*` + JSONB changeset)

## Split repo

This folder can become its own Git repo anytime; frontend stays in the Next.js project and calls this API.
