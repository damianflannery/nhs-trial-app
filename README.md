# NHS Clinical Trial Registration

A Java EE web application for enrolling participants into a clinical trial.  
Built with Servlets/JSP, PostgreSQL, HikariCP, and Flyway; styled with the [NHS Design System v9](https://service-manual.nhs.uk/design-system).

---

## Architecture overview

```
browser → Tomcat 10.1 (Jakarta EE 10)
              │
              ├── PersonServlet  (/person)   – step 1: collects personal details
              ├── MedicalServlet (/medical)  – step 2: collects clinical data, saves both records
              └── AppContextListener         – starts HikariCP pool, runs Flyway migrations
                        │
                        └── PostgreSQL (via HikariCP)
```

The two-step form stores the person object in the HTTP session.  
**No data is written to the database until the user clicks Finish on step 2.**

---

## Privacy note

NHS numbers are [personally identifiable information (PII)](https://digital.nhs.uk/data-and-information/looking-after-information/data-security-and-information-governance/codes-of-practice-for-handling-information-in-health-and-care/code-of-practice-on-confidential-information).  
This application deliberately:

- Excludes NHS numbers from all log output (see `Person.toString()`).
- Never logs raw form parameters that may contain NHS numbers.
- Stores NHS numbers only in the database, which should itself be encrypted at rest in production.

Do **not** add NHS numbers to log statements when extending this application.

---

## Tech stack

| Concern | Technology |
|---|---|
| Runtime | Java 17, Tomcat 10.1, Jakarta EE 10 |
| Database | PostgreSQL 16, HikariCP 5, Flyway 10 |
| UI | JSP, JSTL 3, NHS Design System v9 |
| Build | Maven 3.9, frontend-maven-plugin |
| JS tests | Karma + Jasmine |
| Java tests | JUnit 5, AssertJ, Mockito |
| Integration | TestContainers (PostgreSQL) |
| E2E | Playwright |
| CI | GitHub Actions |

---

## Development setup

### Prerequisites

- Java 17+
- Maven 3.9+
- Node 20+ (only needed if running JS tests outside Maven; Maven downloads its own Node)
- Docker Desktop (for integration tests and E2E tests)
- IntelliJ IDEA (Ultimate recommended for JSP support)

### Clone and build

```bash
git clone <repo-url>
cd nhs-trial-app
mvn package          # compiles, copies NHS assets, packages WAR
```

### IntelliJ configuration

1. Open the project as a Maven project (`File → Open` → select `pom.xml`).
2. Ensure **Project SDK** is set to Java 17 (`File → Project Structure → Project`).
3. Mark `src/main/java` as *Sources Root* and `src/test/java` as *Test Sources Root* (Maven import usually does this automatically).

### Tomcat run configuration

1. Download [Apache Tomcat 10.1](https://tomcat.apache.org/download-10.cgi) and unpack it.
2. In IntelliJ: `Run → Edit Configurations → + → Tomcat Server → Local`.
3. **Server tab**: point *Tomcat Home* at your Tomcat directory.
4. **Deployment tab**: click `+` → *Artifact* → select `nhs-trial-app:war exploded`.
   Set *Application context* to `/`.
5. Click **OK**.

### Environment variable setup in IntelliJ

The application refuses to start if any of the five database environment variables are missing.

In the Tomcat run configuration, go to the **Startup/Connection** tab → **Run** → **Environment variables** and add:

| Variable | Example value |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `nhstrial` |
| `DB_USER` | `nhsuser` |
| `DB_PASSWORD` | `changeme` |

Alternatively, create a local PostgreSQL database:

```sql
CREATE DATABASE nhstrial;
CREATE USER nhsuser WITH PASSWORD 'changeme';
GRANT ALL PRIVILEGES ON DATABASE nhstrial TO nhsuser;
```

Flyway will create the tables automatically on first startup.

---

## Running tests independently

### Java unit tests only

```bash
mvn test
```

Runs everything in `src/test/java` **except** `*IT.java` files (those need Docker).

### Java integration tests (requires Docker)

```bash
mvn verify
```

TestContainers spins up a throwaway PostgreSQL container, applies Flyway migrations, and tears it down after the suite. No local database required.

### JavaScript unit tests (Karma)

```bash
# One-off via npm (requires Node 20 and npm ci first)
npm ci
npm run test:karma

# Or let Maven run it as part of the build (frontend-maven-plugin)
mvn test   # npm run test:karma is not wired into Maven by default; run separately
```

Chrome (or Chromium) must be available on `PATH`. On CI, `ChromeHeadlessCI` launcher is used automatically.

### E2E tests (Playwright)

The E2E suite requires a running Tomcat + Postgres. Use Docker Compose:

```bash
# 1. Build the WAR first
mvn package -DskipTests

# 2. Start the stack (waits for Tomcat health check)
docker compose -f docker-compose.e2e.yml up --wait

# 3. Run Playwright
npm run test:e2e

# 4. Tear down
docker compose -f docker-compose.e2e.yml down -v
```

To run against a locally running Tomcat instead:

```bash
BASE_URL=http://localhost:8080 npm run test:e2e
```

---

## CI pipeline (GitHub Actions)

Triggered on every pull request to `main`. Jobs run in parallel where possible:

| Job | What it does |
|---|---|
| `format-check` | `mvn spotless:check` – fails if code is not Google Java Format compliant |
| `java-unit-tests` | `mvn test` – unit tests only |
| `java-integration-tests` | `mvn verify` – integration tests via TestContainers + Flyway migration validation |
| `js-unit-tests` | Karma + Jasmine (ChromeHeadless) |
| `e2e-tests` | Builds WAR, starts Docker Compose stack, runs Playwright |

The E2E job depends on both Java test jobs passing first.

### Auto-formatting locally

```bash
mvn spotless:apply    # reformat all Java files in-place
mvn spotless:check    # check only (exits non-zero if formatting differs)
```

---

## Project structure

```
src/
  main/
    java/com/nhstrial/
      config/        DatabaseConfig.java        – env var names, context attribute key
      listener/      AppContextListener.java    – startup: HikariCP + Flyway
      model/         Person.java, Medical.java  – domain objects (NHS number NOT in toString)
      validation/    PersonValidator.java       – server-side validation (Modulus 11, DOB ≥18)
                     MedicalValidator.java      – BP range checks
                     ValidationResult.java      – collects field → message errors
      dao/           PersonDao.java             – JDBC INSERT for person table
                     MedicalDao.java            – JDBC INSERT for medical table
                     DaoException.java          – unchecked wrapper for SQLExceptions
      service/       TrialService.java          – transactional save of person + medical
      servlet/       PersonServlet.java         – step 1 form handler
                     MedicalServlet.java        – step 2 form handler + DB save
    resources/db/migration/
      V1__create_person_table.sql
      V2__create_medical_table.sql
    webapp/
      WEB-INF/views/ – person.jsp, medical.jsp, thankyou.jsp, error.jsp (behind WEB-INF)
      WEB-INF/templates/ – header.jsp, footer.jsp
      js/            validation.js              – client-side validation (UMD, Karma-testable)
      nhsuk/         – NHS Design System assets (copied by npm build-assets)
      dashboard.jsp  – public welcome page
  test/
    java/com/nhstrial/
      validation/    PersonValidatorTest.java, MedicalValidatorTest.java
      integration/   PersonDaoIT.java, MedicalDaoIT.java, TestDatabaseHelper.java
    js/              karma.conf.js, validation.spec.js
e2e/
  playwright.config.js
  tests/trial.spec.js
docker/
  Dockerfile.tomcat
docker-compose.e2e.yml
.github/workflows/ci.yml
```

---

## Screenshots

### Participant details form
![Participant details form](art/1_person.png)

### Participant details — validation errors
![Participant details validation](art/2_person_validation.png)

### Participant details — duplicate NHS number / email check
![Duplicate check validation](art/3_person_validation_db.png)

### Clinical measurements form
![Clinical measurements form](art/4_medical.png)

### Clinical measurements — validation errors
![Clinical measurements validation](art/5_medical_validation.png)

### Thank you page
![Thank you page](art/6_thankyou.png)

### Dashboard — all participants
![Dashboard all participants](art/7_dashboard_all.png)

### Dashboard — Female, Drug, age indicator off
![Dashboard female drug no age](art/8_dashboard_female_drug_noage.png)

### Dashboard — Male, Placebo
![Dashboard male placebo](art/9_dashboard_male_placebo.png)
