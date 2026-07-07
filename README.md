# CreditEngine — Automated Credit Scoring & Micro-Lending Engine

A production-structured multi-tenant SaaS platform for Zimbabwean banks, MFIs, and SACCOs. Combines a rules engine with a logistic regression scoring model to approve or decline micro-loans in under two seconds.

---

## What's in this repository

```
credit-engine/
├── core-domain/          Pure Java domain model — no Spring, no JPA
├── api/                  Spring Boot application — all services, controllers, migrations
│   ├── src/main/java/com/creditengine/
│   │   ├── api/          REST controllers (applications, loans, customers, tenants, webhooks)
│   │   ├── config/       Security and CORS configuration
│   │   ├── decision/     HybridDecisionService — rules + model -> outcome
│   │   ├── repository/   JPA entities and Spring Data repositories
│   │   ├── rules/        Hard rules (KYC, fraud, blacklist, account age, active default)
│   │   ├── scoring/      LogisticRegressionScorer + FeatureComputer
│   │   └── service/      AuditService (hash-chained), LoanService (lifecycle)
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/
│           ├── V1__init_schema.sql    Full schema with multi-tenancy
│           └── V2__seed_demo_data.sql Demo customers, loans, and audit events
└── docker-compose.yml    PostgreSQL 16, Redis 7, Kafka + Zookeeper
```

**Frontend deliverables (open in any browser — no install needed):**
- `credit-engine-portal.html` — Lender web portal (12 modules, fully interactive)
- `credit-engine-borrower-app.html` — Borrower mobile app (phone-frame walkthrough)
- `credit-engine-ussd-flow.html` — USSD *155# flow reference

---

## Required tools

Install these before anything else. All are free.

### 1. Java 21 (JDK)

The backend requires Java 21. Check what you have:

```bash
java -version
```

If the output says anything older than 21, or if the command is not found:

**Windows:**
Download and run the installer from https://adoptium.net (choose "Temurin 21").
After install, open a new terminal and run `java -version` to confirm.

**macOS:**
```bash
brew install temurin@21
```
If you do not have Homebrew: https://brew.sh

**Ubuntu / Debian Linux:**
```bash
sudo apt update
sudo apt install -y openjdk-21-jdk
```

**Verify:**
```bash
java -version
# Expected: openjdk version "21.x.x"
```

---

### 2. Docker Desktop

Docker runs PostgreSQL, Redis, and Kafka locally so you do not have to install them manually.

Download from https://www.docker.com/products/docker-desktop (Windows and macOS).

**Ubuntu / Debian Linux:**
```bash
sudo apt update
sudo apt install -y docker.io docker-compose
sudo systemctl start docker
sudo usermod -aG docker $USER
# Log out and back in after this command
```

**Verify:**
```bash
docker --version
docker compose version
```

---

### 3. Git

To clone the repository.

**Windows:** Download from https://git-scm.com
**macOS:** `brew install git` or accept the prompt when you first run `git` in Terminal
**Linux:** `sudo apt install -y git`

---

### 4. Node.js 18+ (for the frontend apps only)

The lender portal and borrower app are self-contained HTML files — open them directly in a browser. Node is only needed if you want to edit and rebuild them.

Download from https://nodejs.org (choose the LTS version).

---

### 5. VS Code (recommended editor)

Download from https://code.visualstudio.com

Useful extensions to install inside VS Code:
- **Extension Pack for Java** (Microsoft) — Java language support, Spring Boot tools
- **Spring Boot Extension Pack** (Pivotal) — run Spring Boot apps from the sidebar
- **Docker** (Microsoft) — manage containers from VS Code
- **REST Client** (Huachao Mao) — test API endpoints from `.http` files inside the editor
- **Gradle for Java** (Microsoft) — Gradle task runner in the sidebar

---

## Running the system

### Step 1 — Clone the repository

```bash
git clone <your-repo-url>
cd credit-engine
```

---

### Step 2 — Start the infrastructure

This starts PostgreSQL 16, Redis 7, and Kafka. It also runs the Flyway migrations automatically the first time the Spring Boot app starts — you do not need to run them manually.

```bash
docker compose up -d
```

Wait about 20 seconds, then confirm everything is running:

```bash
docker compose ps
```

You should see four containers: `credit-engine-postgres`, `credit-engine-redis`, `credit-engine-zookeeper`, `credit-engine-kafka`, all with status `running` or `healthy`.

**If Kafka takes too long to start:** That is normal. Kafka depends on Zookeeper and takes 15–30 seconds on first boot. The Spring Boot app retries the Kafka connection automatically.

---

### Step 3 — Run the backend

From the project root:

```bash
./gradlew :api:bootRun
```

**Windows:**
```cmd
gradlew.bat :api:bootRun
```

First run downloads all dependencies from Maven Central — this takes 2–5 minutes depending on your internet connection. Subsequent runs start in under 10 seconds.

You will see output like:
```
Started CreditEngineApplication in 3.241 seconds
```

The API is now live at **http://localhost:8080**.

---

### Step 4 — Open the frontend files

The lender portal and borrower app are single HTML files. Open them directly:

- **Lender portal:** Open `credit-engine-portal.html` in Chrome or Firefox
- **Borrower app:** Open `credit-engine-borrower-app.html` in Chrome or Firefox
- **USSD flow:** Open `credit-engine-ussd-flow.html` in Chrome or Firefox

No server required. They work offline. The interactive portal already has demo data built in.

---

### Step 5 — Verify the backend is working

Open a new terminal and run:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Submit a loan application for the seeded demo customer
curl -X POST http://localhost:8080/api/v1/applications \
  -H "Content-Type: application/json" \
  -H "X-Tenant-Id: 00000000-0000-0000-0000-000000000001" \
  -d '{
    "customerId": "a1000000-0000-0000-0000-000000000001",
    "amount": 300,
    "currency": "USD",
    "termDays": 30,
    "disbursementRail": "WALLET"
  }'
```

A successful response looks like:
```json
{
  "applicationId": "...",
  "loanId": "...",
  "decision": "APPROVE",
  "score": 742,
  "probabilityOfDefault": 0.042,
  "modelVersion": "v20260601",
  "reasonCodes": [],
  "decisionTimeMillis": 14
}
```

---

## Full API reference

All endpoints accept and return JSON. Include `X-Tenant-Id` header on every request (defaults to the demo tenant if omitted).

### Applications

```
POST   /api/v1/applications
       Body: { customerId, amount, currency, termDays, disbursementRail }
       Returns: { applicationId, loanId, decision, score, pd, modelVersion, reasonCodes, decisionTimeMillis }
```

### Loans

```
GET    /api/v1/loans                          List all loans for the tenant
GET    /api/v1/loans/{id}                     Get a specific loan
POST   /api/v1/loans/{id}/accept-terms        Borrower accepts — triggers disbursement
POST   /api/v1/loans/{id}/repay               Mark loan as repaid
POST   /api/v1/loans/{id}/cancel              Cancel before disbursement
GET    /api/v1/loans/collections              Active delinquent loans queue
```

### Customers

```
POST   /api/v1/customers                      Register a new customer
GET    /api/v1/customers                      List all customers for the tenant
GET    /api/v1/customers/{id}                 Get a customer
PATCH  /api/v1/customers/{id}/kyc?status=     Update KYC status (VERIFIED / REJECTED)
```

### Webhooks (inbound from mobile money providers)

```
POST   /api/v1/webhooks/transactions          Ingest a transaction (idempotent by externalId)
POST   /api/v1/webhooks/kyc-updated           KYC provider callback
```

### Admin

```
GET    /api/v1/admin/dashboard                Portfolio KPIs for the tenant
GET    /api/v1/admin/audit?limit=50           Hash-chained audit log
POST   /api/v1/admin/tenants                  Provision a new bank or MFI
GET    /api/v1/admin/tenants                  List all tenants
PATCH  /api/v1/admin/tenants/{id}/activate    Activate an onboarding tenant
```

### System

```
GET    /actuator/health                       Health check
GET    /actuator/metrics                      Micrometer metrics
```

---

## Running the tests

```bash
./gradlew test
```

Windows:
```cmd
gradlew.bat test
```

Tests cover:
- `LoanStateMachineTest` — every valid and invalid state transition
- `MoneyTest` — arithmetic and currency rules
- `RuleEngineTest` — each hard rule in isolation and in combination
- `ScorerTest` — PD is in [0,1], good customer scores higher than risky, score maps correctly to 0–1000
- `ApplicationControllerTest` — approve and decline paths via MockMvc

Test results appear in `api/build/reports/tests/test/index.html`.

---

## Connecting the frontend portal to the live API

The portal (`credit-engine-portal.html`) uses built-in mock data by default so it works offline. To connect it to your running API, open the file in VS Code, find this line near the top of the script:

```js
const API_BASE = null; // set to 'http://localhost:8080' to use live API
```

Change it to:
```js
const API_BASE = 'http://localhost:8080';
```

Save and refresh in your browser.

---

## Stopping everything

```bash
# Stop the Spring Boot app: press Ctrl+C in the terminal where it's running

# Stop and remove the Docker containers
docker compose down

# To also delete the database data (full reset):
docker compose down -v
```

---

## Environment variables

All have sensible defaults for local development. Override in a `.env` file or as shell variables before running `bootRun`:

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `credit_engine` | Database name |
| `DB_USER` | `credit_engine` | Database user |
| `DB_PASSWORD` | `credit_engine_local` | Database password |
| `SERVER_PORT` | `8080` | API server port |

---

## Common problems

**`./gradlew: Permission denied`**
```bash
chmod +x ./gradlew
```

**`Port 5432 already in use`**
Something else (a local Postgres install) is using that port.
```bash
# Change the port mapping in docker-compose.yml from "5432:5432" to "5433:5432"
# Then update DB_PORT=5433 before running bootRun
```

**`Port 8080 already in use`**
```bash
SERVER_PORT=8081 ./gradlew :api:bootRun
```

**`Connection refused` when calling the API**
Make sure `docker compose up -d` is running and the Spring Boot app started successfully. Check the terminal output for error messages.

**Flyway migration error on startup**
This usually means the database has a partial state from a previous interrupted run.
```bash
docker compose down -v   # destroys the volume
docker compose up -d     # fresh start
./gradlew :api:bootRun   # migrations run clean
```

---

## Project decisions worth explaining in an interview

**Why logistic regression over a neural network?**
With fewer than 50,000 labeled loans, a neural network overfits. Logistic regression is interpretable (you can show a banker exactly which coefficient drives a decision), fast at inference (microseconds — critical for USSD), and auditable. The architecture has a clean upgrade path to gradient-boosted trees once labeled data grows past 50k.

**Why hard rules before the model?**
A fraud-flagged applicant should never reach the model — it wastes compute and adds latency to a guaranteed decline. Rules short-circuit at near-zero cost. This also means the compliance team can add a new hard rule without touching the model.

**Why row-level security for multi-tenancy over schema-per-tenant?**
Schema-per-tenant means every migration fans out to N schemas. At the scale this targets (tens of lenders), that overhead is not worth the marginal isolation benefit. RLS enforces the boundary at the database layer, so even a developer mistake in application code (forgetting a tenant filter) fails closed.

**Why is the audit log hash-chained?**
A privileged database administrator can UPDATE any row. The hash chain means tampering with any event invalidates every event that follows it — the integrity check is O(N) to verify and detectable without any external system. This is what an RBZ examiner actually wants to see.

**Why is FeatureComputer deterministic-synthetic in this build?**
Because there is no production EcoCash API to connect to for development. The same customer UUID always produces the same feature vector, which makes tests repeatable and demos predictable. The comment in the class explains exactly how to replace it with the real SQL window-function queries once you have live transaction data.
