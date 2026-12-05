# Backend — BBSR-explore

This directory contains the Spring Boot backend foundation for **BBSR-explore**.

> **Status:** Spring Boot project initialized. Core application configuration, dependencies, Maven Wrapper, database profiles, and an application context test are in place. Feature APIs and business logic are not yet implemented.

---

## Technology Stack

| Technology | Role |
|---|---|
| Java 25 | Primary backend language |
| Spring Boot 3.5.16 | REST API framework and application lifecycle |
| Spring Security | Authentication and authorization |
| Spring Data JPA / Hibernate | ORM and database persistence |
| MySQL | Primary relational database |
| H2 | Local development and automated test database |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |

---

## Planned Responsibilities

The backend will be responsible for:

- Exposing versioned REST APIs for place discovery, search, comparison, reviews, favorites, and itineraries.
- Implementing user authentication, role-based access control, and profile/preference management.
- Running the Java-based recommendation engine.
- Integrating external Maps/Routing and LLM APIs securely on the server side.
- Supporting administrative venue management, category management, moderation, and audit logging.

---

## Prerequisites

- JDK 25
- Windows PowerShell or Command Prompt (commands below use Windows syntax).
- MySQL Server for the default database configuration.

Maven does not need to be installed separately because the project includes the Maven Wrapper.

---

## Project Structure

```text
backend/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── src/
│   ├── main/
│   │   ├── java/com/bbsrexplore/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── BbsrExploreApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-dev.properties
│   └── test/
│       ├── java/com/bbsrexplore/
│       │   └── BbsrExploreApplicationTests.java
│       └── resources/
│           └── application.properties
├── .env.example
├── mvnw
├── mvnw.cmd
└── pom.xml
```

---

## Configuration

### Default MySQL profile

The default application configuration uses MySQL.

1. Install and start MySQL Server.
2. Create a database named `bbsr_explore`.
3. Configure the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `SERVER_PORT` | Application port (default: 8080) |

The `.env.example` file provides a template. Spring Boot does not automatically load `.env` files; set these variables in your environment before starting the application.

### Local development profile

A local H2 in-memory database is configured for development without requiring MySQL.

Run the application with:

```cmd
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The H2 database is in-memory and its data is lost when the application stops.

---

## Build and Run

Run these commands from the `backend` directory.

### Run automated tests

```cmd
.\mvnw.cmd test
```

### Build the project

```cmd
.\mvnw.cmd clean package
```

### Run with the development H2 profile

```cmd
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

### Run with the default MySQL configuration

```cmd
.\mvnw.cmd spring-boot:run
```

The application runs on `http://localhost:8080` by default.

---

## Testing

The initial automated test verifies that the Spring application context loads successfully.

The test uses an H2 in-memory database so it does not require a running MySQL instance.

---

## Notes

- Spring Security is included. Until custom security configuration and API endpoints are implemented, requests to the root URL may return `401 Unauthorized`. This is expected with the default security configuration.
- The development H2 profile is intended for development, not production.
- Do not commit real database credentials or API keys.
- Swagger/OpenAPI and feature-specific APIs are planned for future implementation.
