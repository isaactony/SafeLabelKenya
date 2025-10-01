## SafeLabel Kenya — Backend (Spring Boot)

SafeLabel helps food and beverage companies check and maintain label compliance for Kenya and the wider EAC markets. This backend provides product and label management, a regulation rule engine, compliance checking, review state, and exports.

### What SafeLabel does
- Product and label data management (ingredients, nutrition facts, claims, manufacturer info)
- Compliance checks for Kenya/EAC using a rule engine (extensible)
  - Missing mandatory fields (net weight, batch number, storage instructions)
  - Ingredient order (descending by ingoing weight)
  - Allergen declaration presence
  - Front-of-pack warning need for high sugar/salt/fat
  - GMO declaration requirement
  - Basic nutrition claim sanity checks (illustrative)
- Review states on labels (pending/approved)
- Exports for production (PDF) and barcodes (PNG)
- Designed for periodic regulation updates (admin tooling to follow)

### Tech stack
- Java 17, Spring Boot 3 (Web, Security, Data JPA, Validation)
- H2 (dev) and PostgreSQL (prod)
- JWT authentication
- iText 8 (PDF) and ZXing (barcode)

## Getting started

### Prerequisites
- Java 17 and Maven installed

### Run (dev profile, H2, port 8081)
```bash
mvn -Dspring-boot.run.profiles=dev spring-boot:run
```

### Run (default profile, PostgreSQL)
Set DB and JWT in `src/main/resources/application.yml` (this file is gitignored):
- spring.datasource.url, username, password
- jwt.secret, jwt.expiration
Then:
```bash
mvn spring-boot:run
```

## How to test main flows (HTTP)
All non-auth endpoints require `Authorization: Bearer <token>`.

1) Register and login
```bash
curl -s -X POST http://localhost:8081/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"tester@safelabel.ke","password":"Passw0rd!","firstName":"Test","lastName":"User","agreedToTerms":true}'

TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"tester@safelabel.ke","password":"Passw0rd!"}' | jq -r '.data.token')
```

2) Create a product
```bash
PRODUCT_ID=$(curl -s -X POST http://localhost:8081/api/products \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{
    "name":"Mango Juice",
    "manufacturerName":"SafeLabel Foods",
    "targetJurisdictions":["KENYA_KEBS"],
    "ingredients":[{"name":"Mango","percentage":60},{"name":"Sugar","percentage":12},{"name":"Water","percentage":28}],
    "nutritionFact":{"servingSize":250,"servingSizeUnit":"ml","totalSugars":12,"sodium":650,"totalFat":0.2}
  }' | jq -r '.data.id')
```

3) Run compliance
```bash
curl -i -X POST http://localhost:8081/api/compliance/run/$PRODUCT_ID \
  -H "Authorization: Bearer $TOKEN"
```

4) Create a label and export
```bash
LABEL_ID=$(curl -s -X POST http://localhost:8081/api/labels \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d "{\"productId\":$PRODUCT_ID,\"version\":\"v1\",\"frontPanelContent\":\"Front\",\"backPanelContent\":\"Ingredients, Nutrition\"}" \
  | jq -r '.data.id')

curl -fS -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/export/label/pdf/$LABEL_ID -o label.pdf

curl -fS http://localhost:8081/api/export/barcode/KE123456789 -o barcode.png
```

## API overview
- Auth: `POST /api/auth/register`, `POST /api/auth/login`
- Products: `POST /api/products`, `GET /api/products`, `GET /api/products/{id}`, `PUT /api/products/{id}`, `DELETE /api/products/{id}`
- Compliance: `POST /api/compliance/run/{productId}`, `GET /api/compliance/history/{productId}`
- Labels: `POST /api/labels`, `GET /api/labels/{id}`
- Export: `GET /api/export/label/pdf/{labelId}`, `GET /api/export/barcode/{contents}`

## Notes on regulations and rule engine
- Current rules implement Kenya/EAC concepts based on public drafts/guides and are illustrative placeholders.
- You can extend the rule set or attach a regulation admin module to manage rule data and versions.

## Security & data
- JWT authentication (set strong `jwt.secret` in non-dev environments)
- Avoid committing secrets; `.gitignore` excludes common secret/config files

## Roadmap
- Admin tooling for regulations and change logs
- CSV/ERP import, advanced validation and layout checks
- Notification of impacted labels on regulation updates


