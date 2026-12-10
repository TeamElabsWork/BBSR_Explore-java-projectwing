# Database — BBSR-explore

This directory contains SQL schema definitions, versioned database
migrations, and database documentation for **BBSR-explore**.

> **Status: Persistence layer implemented and tested.**
> MySQL schema, Flyway migrations, JPA entities, and Spring Data JPA
> repositories have been implemented successfully.

---

## Technology Stack

| Technology | Role |
|---|---|
| MySQL | Primary relational database |
| Spring Data JPA | Repository and data access layer |
| Hibernate | ORM and database schema validation |
| Flyway | Versioned database migrations |
| JUnit 5 | Automated repository testing |
| H2 | In-memory database for application context testing |
| Maven | Dependency management, testing, and build automation |

---

## Data Model

The database consists of 11 core entities.

| Entity | Database Table | Description |
|---|---|---|
| User | users | Registered application users |
| Role | roles | User access control roles |
| Place | places | Venues, coordinates, prices, amenities, and accessibility |
| Category | categories | Venue categories |
| PlaceImage | place_images | Images associated with places |
| Review | reviews | User reviews and ratings |
| Favorite | favorites | User-saved places |
| UserPreference | user_preferences | Category-based user preferences |
| RecommendationInteraction | recommendation_interactions | Recommendation interaction records |
| Itinerary | itineraries | Saved multi-stop travel plans |
| ItineraryStop | itinerary_stops | Ordered stops within an itinerary |

The schema includes primary keys, foreign keys, unique constraints,
check constraints, indexes, and referential integrity rules.

---

## Directory Structure

```text
database/
├── migrations/
│   └── V1__initial_schema.sql
├── schema.sql
└── README.md
```

- `schema.sql`: Reference SQL database schema.
- `migrations/`: Versioned Flyway migration scripts.
- `V1__initial_schema.sql`: Initial migration containing all 11 tables
  and their constraints.
- `README.md`: Database setup and testing documentation.

---

## Prerequisites

- Java 25
- MySQL Server
- MySQL Workbench, DBeaver, or MySQL CLI
- Maven Wrapper provided in the backend directory

---

## Database Setup

### 1. Create the database

Execute the following SQL command in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS bbsr_explore;
```

Flyway creates the required tables automatically when the backend starts.

### 2. Configure environment variables

From PowerShell, inside the backend directory:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bbsr_explore"
$env:DB_USERNAME="root"
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
```

Use the appropriate credentials for your local MySQL installation.

Never commit actual database passwords or other sensitive credentials.

### 3. Start the backend

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway automatically executes pending migrations during startup.

Hibernate validates the database schema against the JPA entities.

---

## Flyway Configuration

The backend uses the following configuration:

```properties
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.jpa.hibernate.ddl-auto=validate
```

Maven copies the migration scripts from `database/migrations`
into the backend classpath.

Flyway maintains migration history in the `flyway_schema_history` table.

To verify migration execution:

```sql
USE bbsr_explore;

SHOW TABLES;

SELECT version, description, script, success
FROM flyway_schema_history;
```

Do not modify an already applied migration script.
Future schema changes should use new versioned migrations, such as:

```text
V2__add_new_fields.sql
V3__update_constraints.sql
```

---

## Persistence Layer

The backend persistence layer is located at:

```text
backend/src/main/java/com/bbsrexplore/
├── entity/
└── repository/
```

All 11 database entities have corresponding JPA entity classes
and Spring Data JPA repositories.

Each repository extends `JpaRepository` to provide standard CRUD
operations.

---

## Repository Testing

Repository integration tests are located at:

```text
backend/src/test/java/com/bbsrexplore/repository/
```

The tests verify:

- Create operations
- Read operations
- Update operations
- Delete operations
- Persistence against a MySQL database

### 1. Create a separate test database

```sql
CREATE DATABASE IF NOT EXISTS bbsr_explore_test;
```

### 2. Configure the test environment

```powershell
$env:RUN_MYSQL_TESTS="true"
$env:TEST_DB_URL="jdbc:mysql://localhost:3306/bbsr_explore_test"
$env:DB_USERNAME="root"
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
```

The MySQL integration tests use the `mysql-test` Spring profile.

Repository tests are transactional and roll back their changes
after execution.

### 3. Run all repository tests

```powershell
.\mvnw.cmd "-Dtest=*RepositoryTest" test
```

### 4. Run the complete build and test suite

```powershell
.\mvnw.cmd clean verify
```

---

## Verified Test Results

| Verification | Result |
|---|---|
| Initial migration on an empty MySQL database | Passed |
| Flyway migration history verification | Passed |
| Hibernate schema validation | Passed |
| Repository CRUD tests | 11/11 Passed |
| Spring Boot application context test | 1/1 Passed |
| Total automated tests | 12/12 Passed |
| Failures | 0 |
| Errors | 0 |
| Skipped tests | 0 |
| Maven clean build and packaging | Passed |

---

## Future Improvements

- Verified Bhubaneswar venue seed data
- Additional repository query methods
- Service-layer integration
- Database performance optimization
- Additional constraint and integration testing