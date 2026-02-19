# Release Manager

A Kotlin + Spring Boot application built with **Onion Architecture**, implementing a deployment tracking challenge.

## Architecture

The project follows **Onion Architecture** with three layers:

- **Domain** — core business entities and logic, no external dependencies
- **Application** — use cases and service interfaces, depends only on Domain
- **Infrastructure** — JPA, REST controllers; depends on Application and Domain

Architectural rules are enforced at build time via **ArchUnit**.


## Tech Stack

- Kotlin
- Spring Boot 4
- Gradle (Kotlin DSL)
- H2
- Flyway
- jOOQ
- MapStruct
- OpenAPI / SpringDoc


## Run the Application

```bash
./gradlew bootRun
```


## Run Tests

```bash
./gradlew test
```


## API

The application exposes a fully documented API via **Swagger UI**.  
All endpoints are prefixed with `/api/v1`.

You can explore and execute requests interactively at: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)


## Notes

- **Logging:** For the purpose of this challenge, no logging was implemented.
- **Security:** No authentication or authorization is implemented.
- **Monitoring:** No monitoring or metrics are configured in this application.
