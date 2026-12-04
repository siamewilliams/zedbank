# ZedBank — Core Banking Platform

A production-oriented **core banking application** built with **Java 21, Spring Boot 3.3, MySQL 8, and JWT authentication**. It combines a secure REST API with a polished server-rendered web console for staff and customers.

ZedBank implements real banking-domain patterns: double-entry accounting, role-based access control, audit trails, idempotent transactions, daily limits, and account statements.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen?style=flat-square&logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8-blue?style=flat-square&logo=mysql)
![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)

---

## Screenshots

| Login | Dashboard |
| --- | --- |
| ![Login](zedbank.png) | ![Dashboard](dashboard.png) |

---

## Features

### Banking core
- **Double-entry ledger** — every transaction produces balanced DEBIT and CREDIT entries with running balances.
- **Deposits, transfers, and reversals** — atomic and concurrency-safe.
- **Account statements** — date-range statements with opening and closing balances.
- **Daily transaction limits** — per-account debit caps enforced at the service and database level.
- **Idempotency keys** — safe retries for the REST API using SHA-256 request hashing.
- **Multi-currency ready** — precise amounts using `BigDecimal`.
- **Customer onboarding** — self-service registration plus a staff customer directory.

### Security
- **JWT authentication** for the REST API (stateless).
- **Session authentication** for the web console (form login).
- **Role-based access control** — `ADMIN`, `TELLER`, `CUSTOMER`.
- **BCrypt** password hashing (strength 12).
- **Account-level authorization** — customers can only view their own accounts and statements.
- **CSRF protection** on the web console, with the REST API kept stateless.

### Operations & observability
- **Audit logging** — actor, action, entity, before/after state, and IP address.
- **Pessimistic locking** — `SELECT ... FOR UPDATE` with deterministic lock ordering.
- **Optimistic locking** — `@Version` on account balances.
- **Flyway migrations** — versioned, repeatable database schema management.
- **Actuator + Prometheus** — health checks and metrics.
- **OpenAPI / Swagger UI** — interactive API documentation.

---

## Web console

| Page | Path | Access |
| --- | --- | --- |
| Login | `/login` | Public |
| Register (open an account) | `/register` | Public |
| Dashboard | `/web/dashboard` | Authenticated |
| Accounts | `/web/accounts` | Authenticated (customers see their own) |
| Account detail | `/web/accounts/{accountNumber}` | Owner or staff |
| Open account | `/web/accounts/create` | Admin / Teller |
| Customers | `/web/customers` | Admin / Teller |
| Deposit | `/web/transactions/deposit` | Admin / Teller |
| Transfer | `/web/transactions/transfer` | Admin / Teller |
| Transaction history | `/web/transactions` | Admin / Teller |
| Statements | `/web/statements` | Owner or staff |
| Audit log | `/web/audit` | Admin |

The UI is built with Thymeleaf, Bootstrap 5, and a custom design system, and is fully responsive with a collapsible mobile sidebar.

---

## Architecture

```text
Browser (Thymeleaf)        REST clients (JWT)
        |                        |
        +-----------+------------+
                    |
        Spring Security filter chains
        (session for web, JWT for /api)
                    |
        Controllers (web + REST)
                    |
        Services (business logic)
        Auth / Account / Transaction / Limit / Idempotency / Statement / Audit
                    |
        Repositories (Spring Data JPA)
                    |
                MySQL 8
```

---

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 3.3.5 |
| Security | Spring Security 6 + JJWT 0.12 |
| Persistence | Spring Data JPA + Hibernate 6 |
| Database | MySQL 8 |
| Migrations | Flyway |
| Web UI | Thymeleaf + Bootstrap 5 |
| API docs | SpringDoc OpenAPI |
| Build | Maven |
| Observability | Actuator + Micrometer + Prometheus |
| Testing | JUnit 5 + Testcontainers |

---

## Quick start

### Prerequisites
- Java 21
- MySQL 8 running locally
- The bundled Maven wrapper (`mvnw`)

### 1. Create the database

```sql
CREATE DATABASE banking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> The JDBC URL also sets `createDatabaseIfNotExist=true`, so this is optional for local development.

### 2. Configure environment variables

**Windows (PowerShell):**
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="a-64-plus-character-secret-used-for-hs256-token-signing-please-change"
```

**Linux / macOS:**
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=a-64-plus-character-secret-used-for-hs256-token-signing-please-change
```

### 3. Run

```powershell
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

### 4. Open the app

| URL | Purpose |
| --- | --- |
| http://localhost:8080 | Web console |
| http://localhost:8080/swagger-ui.html | API documentation |
| http://localhost:8080/actuator/health | Health check |

---

## Spring Boot commands

Run these from the project root (`C:\dev\Zed bank`). Stop a running app with `Ctrl+C`.

| Task | Windows (PowerShell) | Linux / macOS |
| --- | --- | --- |
| Check Java / Maven | `.\mvnw.cmd -v` | `./mvnw -v` |
| Run in dev mode | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Run with the `prod` profile | `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=prod` | `./mvnw spring-boot:run -Dspring-boot.run.profiles=prod` |
| Run on a different port | `.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` | `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` |
| Clean and build | `.\mvnw.cmd clean package` | `./mvnw clean package` |
| Build without tests | `.\mvnw.cmd clean package -DskipTests` | `./mvnw clean package -DskipTests` |
| Compile only | `.\mvnw.cmd compile` | `./mvnw compile` |
| Run all tests | `.\mvnw.cmd test` | `./mvnw test` |
| Run one test class | `.\mvnw.cmd test -Dtest=TransactionServiceTest` | `./mvnw test -Dtest=TransactionServiceTest` |
| Run the packaged JAR | `java -jar target\banking-app-2.0.0.jar` | `java -jar target/banking-app-2.0.0.jar` |
| Run the JAR in production | `java -jar target\banking-app-2.0.0.jar --spring.profiles.active=prod` | `java -jar target/banking-app-2.0.0.jar --spring.profiles.active=prod` |

Set JVM options for `spring-boot:run`:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx512m"
```

> The `prod` profile requires `DB_PASSWORD` and `JWT_SECRET` to be set; otherwise startup fails fast by design.

---

## Default users

Created automatically on first startup (passwords are configurable):

| Username | Password | Role | Capabilities |
| --- | --- | --- | --- |
| `admin` | `Admin@123` | ADMIN | Full access, audit log |
| `teller` | `Teller@123` | TELLER | Accounts, deposits, transfers |

Customers can be created via `/register` or `POST /api/auth/register`.

Override the seeded passwords with environment variables:

```text
SEED_ADMIN_PASSWORD=...
SEED_TELLER_PASSWORD=...
```

> Change all default credentials before deploying to production.

---

## Try the full flow

1. Register a customer at `/register`.
2. Sign in as `teller`.
3. Open an account for the customer from **Customers → Open Account**.
4. Deposit funds from **Deposit**.
5. Open a second account and transfer funds between accounts.
6. Review **Transactions**, generate a **Statement**, and (as `admin`) inspect the **Audit Log**.

---

## REST API examples

### Register a customer

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "chanda",
    "email": "chanda@example.com",
    "password": "Password123!",
    "firstName": "Chanda",
    "lastName": "Mwale",
    "phone": "0971234567",
    "dateOfBirth": "1995-05-10",
    "nationalId": "123456/78/9",
    "address": "Lusaka, Zambia"
  }'
```

### Log in and get a JWT

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"teller","password":"Teller@123"}'
```

### Transfer with idempotency

```bash
curl -X POST http://localhost:8080/api/transactions/transfer \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: $(uuidgen)" \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountNumber": "1000000001",
    "toAccountNumber": "1000000002",
    "amount": 1000.00,
    "description": "Test transfer"
  }'
```

### Generate a statement

```bash
curl "http://localhost:8080/api/statements/1000000001?from=2026-01-01T00:00:00&to=2026-12-31T23:59:59" \
  -H "Authorization: Bearer $TOKEN"
```

### Reverse a transaction (admin)

```bash
curl -X POST http://localhost:8080/api/transactions/TXN-20260101-123456/reverse \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"reason":"CUSTOMER_REQUEST","notes":"Wrong amount"}'
```

---

## Configuration

Key environment variables:

| Variable | Default | Description |
| --- | --- | --- |
| `DB_HOST` | `localhost` | Database host |
| `DB_PORT` | `3306` | Database port |
| `DB_NAME` | `banking_db` | Database name |
| `DB_USERNAME` | `root` | Database user |
| `DB_PASSWORD` | _(empty)_ | Database password |
| `JWT_SECRET` | dev-only default | HS256 signing secret (64+ chars) |
| `SEED_ADMIN_PASSWORD` | `Admin@123` | Seeded admin password |
| `SEED_TELLER_PASSWORD` | `Teller@123` | Seeded teller password |

The `prod` profile requires `DB_PASSWORD` and `JWT_SECRET` to be set explicitly and fails fast if they are missing.

---

## Docker

Build and run the full stack (MySQL + app + Adminer):

```powershell
# Windows (PowerShell)
$env:JWT_SECRET="a-64-plus-character-secret-used-for-hs256-token-signing-please-change"
docker compose up --build -d
```

```bash
# Linux / macOS
export JWT_SECRET="a-64-plus-character-secret-used-for-hs256-token-signing-please-change"
docker compose up --build -d
```

| Service | URL |
| --- | --- |
| ZedBank | http://localhost:8080 |
| Adminer | http://localhost:8081 |
| MySQL | localhost:3306 |

Set at least `DB_ROOT_PASSWORD`, `JWT_SECRET`, `SEED_ADMIN_PASSWORD`, and `SEED_TELLER_PASSWORD` for a real deployment.

---

## Testing

```powershell
# Windows
.\mvnw.cmd test
```

```bash
# Linux / macOS
./mvnw test
```

Integration tests use Testcontainers to provision a real MySQL instance.

---

## Production checklist

- Set a strong, unique `JWT_SECRET` (64+ characters).
- Change the seeded admin and teller passwords.
- Run behind TLS (HTTPS) with a reverse proxy.
- Use a dedicated, least-privilege database user.
- Enable the `prod` Spring profile.
- Restrict access to `/actuator` and `/swagger-ui` at the network edge.
- Ship logs and metrics to your observability stack.

---

## Roadmap

- [ ] Refresh tokens with rotation
- [ ] Two-factor authentication (TOTP)
- [ ] PDF statement export
- [ ] Kafka event publishing
- [ ] Maker-checker approval for large transfers
- [ ] Interest calculation scheduler
- [ ] Multi-currency FX conversion

---

## License

MIT — see [LICENSE](LICENSE).

---

## Author

**William Siame** — Software Engineer, Zambia
- Email: siamewilliam10@gmail.com
- Website: [simztech.site](https://simztech.site)
- GitHub: [github.com/siamewilliams](https://github.com/siamewilliams)
