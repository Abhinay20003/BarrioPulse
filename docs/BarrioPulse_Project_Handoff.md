# BarrioPulse --- Project Handoff & Development Checkpoint

**Last updated:** October 29, 2026\
**Purpose:** Resume the BarrioPulse project in a future ChatGPT
conversation without repeating setup or guessing what has already been
done.

## 1. Project overview

BarrioPulse is a neighborhood wellness opportunity analytics platform
being developed for ChiEAC.

**Intended stack** - Backend API: Java 21, Spring Boot, Spring Security,
Spring Data JPA, PostgreSQL, Flyway, Validation, Actuator - Analytics:
Python / FastAPI - Frontend: React + TypeScript - Local infrastructure:
Docker - Delivery goals: deployed HTTPS app, documentation, demo/pilot
report, and CI/CD

**Core requirements captured from the project brief summary** -
Instructor accounts, profiles, and wellness offerings - Public bilingual
survey builder with up to three custom questions, shareable link, and QR
code - CSV, JSON, and XLSX import with column mapping, normalization,
validation, and import report - Analytics aggregation and transparent
Opportunity Score - 90% bootstrap confidence interval using 1,000
resamples - Low-confidence flag when fewer than 15 interested
respondents are available - Suppress candidate results when the relevant
sample is fewer than 5 - K-means segmentation - Dashboard separates
respondent survey data from public ACS neighborhood context - PDF and
CSV exports - Privacy controls: no PII, redact email addresses/phone
numbers from free text, and small-cell suppression - ACS data is
contextual only and must not be included in the Opportunity Score

Opportunity Score weights captured so far:

`Score = 0.30 I + 0.20 S + 0.20 A + 0.15 L + 0.15 X`

Confirm the full brief for the exact meanings/scaling of I, S, A, L, and
X before implementing scoring. Do not invent definitions.

**Out of scope in the brief summary:** maps, payments, booking, chatbot,
predictive ML, native mobile apps.

**Planning and ownership notes** - Planned project window: October
26--December 13, 2026, with buffer through December 18. - Target effort:
approximately 95--100 hours. - The brief summary mentioned 12--15
hours/week; the user later confirmed a 21-hour/week fellowship
commitment. Confirm how the current project allocation relates to the
fellowship commitment. - ChiEAC owns the final product. The user may
showcase approved work on LinkedIn and retain GitHub access, using
synthetic data as appropriate. - Weekly LinkedIn posts were mentioned in
the brief.

## 2. Local development environment

The user is working on a Mac with Apple M3 and 8 GB RAM.

  -----------------------------------------------------------------------
  Component                           Observed version/status
  ----------------------------------- -----------------------------------
  macOS                               26.5.1

  Architecture                        arm64 / Apple M3

  Java                                Oracle Java 21.0.6

  Maven                               Maven Wrapper; `./mvnw -version`
                                      reported Maven 3.10.0

  Node.js                             v22.14.0

  npm                                 10.9.2

  Python                              Python 3.13.5 via Anaconda was
                                      present; Python 3.12 isolated
                                      environment was recommended for
                                      analytics

  Docker                              28.0.4

  Docker Compose                      2.34.0

  STS                                 Spring Tool Suite 4.28.1.RELEASE

  Host PostgreSQL                     Postgres.app PostgreSQL 18.6 on
                                      port 5432

  Git                                 Initially 2.15.0; later upgraded to
                                      2.56.0

  Homebrew                            7.0.10
  -----------------------------------------------------------------------

**Important:** Leave the existing local PostgreSQL service on port 5432
alone. BarrioPulse uses a separate PostgreSQL Docker container on host
port 5433.

## 3. Repository and folder layout

Project root:

`/Users/abhinaykumarnalband/BarrioPulse`

Scaffolding created:

``` text
BarrioPulse/
├── api/
├── analytics/
│   ├── app/
│   │   ├── loaders/
│   │   ├── normalization/
│   │   ├── scoring/
│   │   ├── segmentation/
│   │   ├── reports/
│   │   └── services/
│   ├── tests/
│   ├── main.py
│   └── requirements.txt
├── web/
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── features/
│       ├── api/
│       └── i18n/
├── infra/
├── docs/
├── .github/
│   └── workflows/
├── .env.example
├── .gitignore
└── README.md
```

Some folders are only scaffolding. Application-specific features have
not yet been implemented. The Spring Initializr project is in `api/`.

## 4. Spring Boot project configuration

Generated with Spring Initializr: - Maven, Java - Spring Boot
**4.1.2** - Group: `org.chieac` - Artifact: `barriopulse-api` - Package:
`org.chieac.barriopulse` - Packaging: JAR - Java: 21

Dependencies selected: - Spring Web - Spring Security - Spring Data
JPA - PostgreSQL Driver - Flyway Migration - Validation - Spring Boot
Actuator

The downloaded project was copied from `~/Downloads/barriopulse-api`
into:

`/Users/abhinaykumarnalband/BarrioPulse/api`

The Maven Wrapper is present and executable. Use `./mvnw` rather than
assuming global Maven is installed.

### Build status

This command succeeded on October 29, 2026:

``` bash
cd /Users/abhinaykumarnalband/BarrioPulse/api
./mvnw clean compile
```

Output included `BUILD SUCCESS`, compiling one Java source file. The JAR
packaging command had also succeeded earlier.

Main class:

`api/src/main/java/org/chieac/barriopulse/BarriopulseApiApplication.java`

The main class is still the Spring Initializr starter. No
application-specific REST controllers, entities, or repositories have
been created yet.

## 5. Current `application.properties`

File:

`api/src/main/resources/application.properties`

The user added these local development settings:

``` properties
spring.application.name=barriopulse-api

server.port=8081

spring.datasource.url=jdbc:postgresql://localhost:5433/barriopulse
spring.datasource.username=barriopulse_user
spring.datasource.password=barrio_dev_password
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true

management.endpoints.web.exposure.include=health,info
```

This is local development configuration. Before deployment, externalize
secrets through environment variables or a secrets manager. Do not
commit real credentials. The displayed password is for local development
only.

## 6. PostgreSQL Docker container

Container successfully created and confirmed ready: - Container:
`barriopulse-postgres` - Image: `postgres:16` - Database:
`barriopulse` - Username: `barriopulse_user` - Development password:
`barrio_dev_password` - Host port: `5433` - Container port: `5432` -
Volume: `barriopulse_pgdata`

Command used:

``` bash
docker run --name barriopulse-postgres \
  -e POSTGRES_DB=barriopulse \
  -e POSTGRES_USER=barriopulse_user \
  -e POSTGRES_PASSWORD=barrio_dev_password \
  -p 5433:5432 \
  -v barriopulse_pgdata:/var/lib/postgresql/data \
  -d postgres:16
```

Readiness was confirmed with:

``` bash
docker exec barriopulse-postgres pg_isready -U barriopulse_user -d barriopulse
```

Output: `/var/run/postgresql:5432 - accepting connections`

To check it later:

``` bash
docker ps --filter name=barriopulse-postgres
docker exec barriopulse-postgres pg_isready -U barriopulse_user -d barriopulse
```

Do not delete the volume if preserving local database data matters. If
the container already exists, inspect it rather than running
`docker run` again.

## 7. Runtime status --- application starts successfully

The application was run from STS using:

**Right-click `BarriopulseApiApplication.java` → Run As → Spring Boot
App**

Initial startup attempts failed because the datasource URL was missing
and then because port 8080 was occupied.

### Port conflict

Docker is running a CVAT environment. The `traefik` container maps host
port 8080:

`0.0.0.0:8080->8080/tcp`

Do **not** stop or remove CVAT containers to solve this conflict.
BarrioPulse was configured to use port **8081**.

### Confirmed successful startup

Latest log reported: - Spring Boot 4.1.2 - Java 21.0.6 - Tomcat started
on port 8081 - Hikari connection pool started successfully - PostgreSQL
16.15 connected at `jdbc:postgresql://localhost:5433/barriopulse` - JPA
EntityManagerFactory initialized - `Started BarriopulseApiApplication`

The user opened `http://localhost:8081/actuator/health` and received:

``` json
{"groups":["liveness","readiness"],"status":"UP"}
```

**Current state:** the starter application is running and its health
endpoint returns UP. It is not yet the completed BarrioPulse product.

Run/stop: - Start: STS → right-click `BarriopulseApiApplication.java` →
**Run As → Spring Boot App** - Stop: use the red **Terminate** button
for the correct STS Console. - Health URL:
`http://localhost:8081/actuator/health`

## 8. Flyway and database schema status

The current startup log reported: - Successfully validated 0
migrations - Warning: no migrations found - Flyway created its
`flyway_schema_history` table - Schema reported up to date because no
migration files exist - JPA found 0 repository interfaces

This is expected at the starter-project stage. **The first real
implementation task is to create a Flyway migration**, for example:

`api/src/main/resources/db/migration/V1__create_initial_schema.sql`

Do not create it until the initial entities and requirements have been
planned. The schema should reflect BarrioPulse's real needs, not
arbitrary tables.

Current JPA setting is `spring.jpa.hibernate.ddl-auto=validate`; once
entities are added, matching tables must exist from migrations or
Hibernate validation may fail.

## 9. STS XML / Maven IDE warnings still unresolved

In STS, `pom.xml` still has red markers. The Problems panel previously
showed: 1.
`Downloading external resources is disabled. [DownloadResourceDisabled]`
2.
`cvc-elt.1.a: Cannot find the declaration of element 'project'. [cvc-elt.1.a]`
3.
`Cannot access Key[type=org.apache.maven.project.MavenProject, annotation=[none]] outside of a scoping block`

The project has nevertheless built successfully with the Maven Wrapper
and started from STS. These appear to be IDE XML validation / Maven
integration issues, but the exact cause has not been confirmed.

Do not modify the POM schema URL or remove build-path entries without
evidence. Refreshing the project and running Maven Update Project did
not remove the visible markers. Earlier missing build-path entries
were: - `src/test/resources` - `target/generated-sources/annotations` -
`target/generated-test-sources/test-annotations`

`mvn clean compile` regenerated `target`, but the XML markers remained.
Troubleshoot separately; they are not currently blocking runtime.

## 10. Other startup warnings

The latest startup log also reported: - `spring.jpa.open-in-view` is
enabled by default. Consider setting `spring.jpa.open-in-view=false`
when appropriate. - Spring Security generated a temporary development
password because the security starter is active without a custom
security configuration.

The generated password is not a production authentication design.
Implement the actual authentication and authorization model later. Do
not use the generated password in a deployed system.

## 11. Exact next steps

Proceed one step at a time and ask the user to report the result before
moving on.

### Recommended next task: plan the database schema

1.  Revisit the full BarrioPulse project brief and confirm required
    entities and fields.
2.  Identify the minimum viable schema: instructor/account, profile,
    wellness offering, survey definition, survey response, and
    supporting tables only if the brief requires them.
3.  Plan privacy-conscious fields and relationships; avoid direct
    identifiers or unnecessary personal data.
4.  Create the first Flyway migration under
    `api/src/main/resources/db/migration/`.
5.  Add entity classes and repositories matching the migration.
6.  Run the application and resolve migration/validation errors.
7.  Add a small status or first API endpoint and test it.
8.  Then implement authentication, import/normalization, analytics
    integration, and remaining features in a planned order.

Do not implement the whole product in one step. Keep changes small and
verify each one.

### Later project work

-   Build the Python analytics service in an isolated Python environment
    (Python 3.12 was recommended).
-   Implement normalization, scoring, confidence intervals, and
    segmentation according to the brief.
-   Build the React + TypeScript UI and i18n.
-   Add tests, CI, Docker setup, documentation, deployment, and
    demo/pilot materials.
-   Verify privacy and sample-suppression requirements.

## 12. Resume prompt for a new ChatGPT conversation

Upload this Markdown file and say:

> Continue my BarrioPulse project from this handoff file. Treat it as
> the current state, do not repeat completed setup. First help me plan
> and implement the initial Flyway database migration, following the
> project brief. Work step by step, explain exactly where each file goes
> in Spring Tool Suite, and wait for my output before moving on.

If available, also attach the original BarrioPulse project brief/PDF so
exact field names, score component definitions, and requirements can be
checked rather than guessed.

## 13. Current status summary

  -----------------------------------------------------------------------
  Area                                Status
  ----------------------------------- -----------------------------------
  Repository and folders              Created

  Spring Boot starter                 Generated and imported into STS

  Java/Maven compile                  Successful

  PostgreSQL Docker                   Running and ready

  Spring datasource connection        Successful

  API health endpoint                 `UP` at port 8081

  Flyway schema migrations            Not yet created

  Application-specific                Not yet implemented
  entities/repos/controllers          

  Python analytics service            Scaffolding only

  React frontend                      Scaffolding only

  STS XML/Maven markers               Still visible, non-blocking so far

  Full product implementation         Not started beyond initial setup
  -----------------------------------------------------------------------
