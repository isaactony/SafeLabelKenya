# SafeLabel Kenya - Backend (Spring Boot)

Java 17 Spring Boot backend for label compliance checking focused on Kenya/EAC. Implements JWT auth, product management, and a Kenya rules engine (draft thresholds and checks) for quick iteration.

## Quickstart

1. Ensure Java 17 and Maven are installed.
2. Create PostgreSQL database `safelabel_db` and export env if needed.
3. Run:
```bash
mvn spring-boot:run
```

Default profiles: dev uses H2 in-memory; default uses Postgres configured in `src/main/resources/application.yml`.

## Configuration
- `application.yml`: Postgres, JWT secret/expiry, logging
- `application-dev.yml`: H2 profile (`-Dspring.profiles.active=dev`)

## API Overview
- Auth: `POST /api/auth/register`, `POST /api/auth/login`
- Products: `POST /api/products`, `GET /api/products`, `GET /api/products/{id}`, `PUT /api/products/{id}`, `DELETE /api/products/{id}`
- Compliance: `POST /api/compliance/run/{productId}`, `GET /api/compliance/history/{productId}`

All non-auth endpoints require `Authorization: Bearer <token>`.

## Kenya Rule Engine (Initial)
Implements checks including:
- Mandatory fields: netWeight, batchNumber, storageInstructions (DEAS 38:2024)
- Ingredient order by descending ingoing weight (DEAS 38:2024)
- Allergen declaration presence
- Front-of-pack warning thresholds (illustrative): high sugar/salt/fat (DEAS 1247:2024)
- GMO declaration (Biosafety Regulations 2012)

These are placeholders and should be replaced/extended with authoritative thresholds and texts.

## Next Steps
- Add Label service/controller and exports (PDF, barcode)
- Add Regulation admin CRUD and versioning
- Integrations (CSV/ERP import)


