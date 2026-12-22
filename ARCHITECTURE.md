# Global Architecture and Standards - ft_transcendence

This document defines the technical structure of the monorepo, the microservices ecosystem, and the development standards for the `ft_transcendence` project.

---

## 1. Macro-Architecture (The Monorepo)

The project uses a backend microservices architecture developed in Java (Spring Boot) and a frontend in TypeScript. The entire ecosystem is containerized and orchestrated using Docker Compose.

```text
ft_transcendence/
├── docker-compose.yml       # Main orchestrator for all containers
├── .env                     # Global environment variables (DO NOT commit to Git)
├── frontend/                # Client application (TypeScript)
│   └── Dockerfile
└── backend/                 # Microservices ecosystem (Spring Boot)
    ├── user-service/        # Identity management, profiles, and authentication (JWT)
    ├── chat-service/        # Real-time messaging
    ├── tournament-service/  # Matchmaking logic, matches, and tournaments
    └── community-service/   # Forums, friends, and blocks
```

---

## 2. Database Ecosystem

* **Engine:** PostgreSQL.
* **Isolation:** Each microservice exclusively owns its own data. `user-service` cannot directly read the `chat-service` database. If a service needs data from another module, it must communicate over the network (REST API or messaging).
* **ORM:** Spring Data JPA (Hibernate) is used with `ddl-auto=update` for automatic schema generation in development environments.
* **Security:** Database credentials are never hardcoded in the source code. They are injected via `.env` / Vault into each service's `application.properties`.

---

## 3. Internal Microservice Architecture

Every microservice inside `/backend` must follow a **Layered Architecture** to guarantee separation of concerns and avoid spaghetti code.

```text
src/main/java/com/ft_transcendence/<microservice_name>/
├── config/       # Global settings (Security, CORS, JWT, WebSockets)
├── controller/   # REST API: HTTP entry points (@RestController)
├── dto/          # Data Transfer Objects: Models for sending/receiving data from the frontend
├── entity/       # Exact table models in PostgreSQL (@Entity)
├── exception/    # Global error interceptors (@ControllerAdvice)
├── repository/   # Database connection interfaces (JpaRepository)
└── service/      # Core brain: Business logic and domain rules (@Service)
```

### Strict Flow Rules

1. **Unidirectional flow:** `Controller` ➔ `Service` ➔ `Repository`.
2. **No layer skipping:** A `Controller` must never call a `Repository` directly.
3. **DTO encapsulation:** Never return a full `Entity` to the frontend. Always filter data through a `DTO` (e.g., return `UserResponseDto` instead of `User` to avoid exposing encrypted passwords).

---
