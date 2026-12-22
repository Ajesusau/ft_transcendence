*This project has been created as part of the 42 curriculum by albmarqu, aleortiz, anareval, ltirado-, mpintor-.*

# Transcendencitos — `ft_transcendence`

## Description

**Transcendencitos** is a full-stack, real-time sports tournament and community web platform built on a containerized microservices architecture as part of the `ft_transcendence` project at 42 Málaga.

Rather than embedding an arcade game inside the browser, Transcendencitos solves real-world club competition management (such as tennis or tabletop tournaments). Administrators organize physical tournaments with a 16-player single-elimination capacity, locations, and registration deadlines, while players register accounts, manage friendships, chat in real time, and follow automated brackets and live leaderboards.

### Key Features

- **Secure Multi-Method Authentication**: Local email/password registration and login (BCrypt hashing, stateless JWTs with Redis revocation), **42 Intra OAuth 2.0** login, **TOTP Two-Factor Authentication (2FA)** with QR code provisioning, and email-based password recovery.
- **Real-Time Social Ecosystem**: Username search, friend request workflows, friend lists, live presence indicators (`Online`, `Away/AFK`, `Offline`), and persistent 1-on-1 instant messaging over **WebSockets (STOMP)** backed by **Redis Pub/Sub**.
- **Custom Tournament & Bracket Engine**: Tournament lifecycle management (create, edit, delete, join/leave before deadline, max 16 participants), scheduled automatic random draws, single-elimination binary match trees, round-by-round admin score entry, sequential round closure, and live stage/points rankings.
- **Role-Based Administration & GDPR Compliance**: Dedicated admin dashboard for user CRUD, privilege management (with last-admin safeguards), avatar moderation, 2FA resets, and tournament scoring; self-service GDPR JSON + avatar export via email and username-confirmed cascading account deletion across microservices.
- **Hardened Infrastructure & Global Accessibility**: Single-command Docker Compose deployment of 9 containers behind an HTTPS-only **Nginx + OWASP ModSecurity WAF** reverse proxy, **HashiCorp Vault** secret isolation via per-service AppRoles, full internationalization (**Spanish, English, Arabic**) with seamless **RTL layout mirroring**, cross-browser support (**Chrome, Firefox, Edge**), and accessible **Privacy Policy** and **Terms of Service** pages.

---

## Table of Contents

- [Team Information](#team-information)
- [Project Management](#project-management)
- [Technical Stack](#technical-stack)
- [Architecture & Database Schema](#architecture--database-schema)
- [Features List](#features-list)
- [Modules](#modules)
- [Individual Contributions](#individual-contributions)
- [Instructions](#instructions)
- [Resources & AI Usage](#resources--ai-usage)

---

## Team Information

All required project roles defined in the subject are assigned across the five team members:

| 42 Login | Assigned Role(s) | Responsibilities |
| :--- | :--- | :--- | 
| **`anareval`** | **Project Manager (PM) / Scrum Master**, Backend & DevOps Developer | Coordinated sprints, planning sessions, task tracking. Defined the monorepo microservices architecture and security model; oversaw PR reviews and branch integration; led `user-service`, authentication (JWT, OAuth 42, TOTP 2FA), HashiCorp Vault AppRole secret management, admin user management, and cross-service GDPR export/erasure. |
| **`albmarqu`** | **Product Owner (PO)**, Lead Frontend Developer | Defined product vision, UX flows, and backlog priorities; validated user-facing deliverables; led the React 19 + TypeScript + Tailwind CSS v4 frontend, auth/admin/social views, protected admin routing, and legal pages. |
| **`aleortiz`** | **Technical Lead / Architect**, Backend & Infrastructure Developer | Coordinated cross-service integration; developed `websockets-service` (STOMP broker, JWT channel interceptor, Redis Pub/Sub relays, presence tracking), `social-service` friendships, Nginx + OWASP ModSecurity WAF, and Docker Compose orchestration. |
| **`mpintor-`** | **Backend Developer** (Tournament Engine & Data Modeling) | Engineered the `tournament-service` domain logic, JPA entities and cascade relationships, scheduled automatic draws (`TournamentDrawScheduler`), single-elimination bracket generation, round closure & point validation services, ranking calculations, and standardized REST response contracts. |
| **`ltirado-`** | **Full-Stack Developer** (Tournament UI, Brackets & Rankings) | Built the interactive tournament frontend, visual bracket rendering, round scoring and phase-closure workflows, inscription validations, 3-language internationalization (`es`, `en`, `ar`) and full RTL layout mirroring.|

---

## Project Management

### Work Organization & Git Workflow

The team followed a structured Git workflow documented in [`CONTRIBUTING.md`](CONTRIBUTING.md):

- **Permanent Protected Branches**:
  - `main`: Production-ready, stable releases only.
  - `develop`: Primary integration branch where completed features are verified together.
- **Short-Lived Working Branches** (branched from `develop` in kebab-case):
  - `feature/*` for new end-to-end capabilities (e.g., `feature/tournament-bracket`, `feature/cascade-export-delete`, `feature/websocket-friends`).
  - `fix/*` for bug fixes and UI refinements (e.g., `fix/rtl`, `fix/console-warnings`, `fix/websocket-breach`).
  - `chore/*` for refactoring and maintenance.
  - `config/*` for Docker, Nginx, and environment configuration updates.
- **Pull Requests & Commit Conventions**: Over 160 Pull Requests were reviewed and merged into `develop`. Commit messages follow Conventional Commits (`feat`, `fix`, `docs`, `style`, `refactor`, `test`) optionally scoped to `(front)`, `(back)`, or `(devops)`.
- **Shared Engineering Contracts**:
  - [`ARCHITECTURE.md`](ARCHITECTURE.md) established the monorepo layout, database isolation rules, strict unidirectional layering (`Controller -> Service -> Repository`), and mandatory DTO encapsulation.
  - [`RESPONSES.md`](RESPONSES.md) defined the shared HTTP status code and JSON error/success envelope contract between Spring Boot and React.

### Tools Used

- **Git & GitHub**: Source control, Issues, Pull Requests, and peer code reviews.
- **Docker & Docker Compose**: Consistent containerized environments across development and evaluation.
- **IntelliJ IDEA / VS Code HTTP Clients**: Shared REST API testing files and endpoint verification.

### Communication Channels

- **In-person & Text Messaging**: Regular syncs and sprint planning sessions at 42 Málaga campus and on WhatsApp to track milestones and resolve blockers.
- **Team Messaging**: Asynchronous coordination for API contract changes, PR review handoffs, and integration debugging.

---

## Technical Stack

### Frontend

- **React 19** (`react`, `react-dom` `^19.2.8`) with **TypeScript** (`~6.0.2`)
- **Vite 8** (`vite` `^8.3.0`) for fast HMR development and production bundling
- **Tailwind CSS v4** (`tailwindcss` `^4.3.3`, `@tailwindcss/vite`)
- **React Router DOM v7** (`^7.18.4`) for client-side and role-protected routing
- **`i18next`** (`^25.8.2`) & **`react-i18next`** (`^16.5.4`) for multi-language support and dynamic RTL/LTR switching
- **`@stomp/stompjs`** (`^7.0.0`) for STOMP-over-WebSocket communication
- **`qrcode.react`** (`4.2.0`) for rendering TOTP 2FA QR codes
- **`react-icons`** (`^5.5.0`) and **ESLint 10**

### Backend

- **Java 21 (LTS)** and **Maven**
- **Spring Boot 3.2.4**:
  - `spring-boot-starter-web` (REST APIs & multipart avatar uploads)
  - `spring-boot-starter-security` (stateless JWT filter chains & RBAC)
  - `spring-boot-starter-data-jpa` (Hibernate ORM & declarative `@Transactional` boundaries)
  - `spring-boot-starter-validation` (Jakarta Bean Validation on request DTOs)
  - `spring-boot-starter-websocket` (STOMP message broker & channel interceptors)
  - `spring-boot-starter-data-redis` (Pub/Sub messaging, token blacklists, presence & OAuth tickets)
  - `spring-boot-starter-mail` (SMTP password resets, GDPR exports & deletion confirmations)
- **Spring Cloud Vault Config** (`2023.0.1`) for dynamic AppRole secret retrieval
- **JWT** (`0.11.5`) for HMAC-SHA256 JWT signing and verification
- **`com.j256.two-factor-auth`** (`1.3`) for RFC 6238 TOTP generation and verification
- **Lombok** for concise boilerplate-free entities, services, and DTOs

### Database & In-Memory Store

- **PostgreSQL 15** (`postgres:15-alpine`): Primary relational database managed through Spring Data JPA / Hibernate ORM.
- **Redis** (`redis:alpine`, Append-Only File persistence enabled): Shared real-time Pub/Sub event bus, JWT revocation blacklist, ephemeral OAuth 42 exchange tickets, password reset tokens, and multi-session user presence store.

### Security & Infrastructure

- **Nginx + OWASP ModSecurity CRS** (`owasp/modsecurity-crs:nginx-alpine`): Hardened HTTPS reverse proxy (`TLSv1.2`/`TLSv1.3` on port `443`), WebSocket upgrade gateway, and Web Application Firewall (`MODSEC_RULE_ENGINE=On`).
- **HashiCorp Vault**: KV v2 secrets engine with automated initialization/unsealing, isolated key/data volumes, and least-privilege per-service AppRole authentication.
- **Docker Compose & GNU Make**: Orchestrates all **9 containers** on an isolated bridge network (`transcendence-net`) with healthchecks and dependency ordering.

### Justification for Major Technical Choices

| Choice | Justification |
| :--- | :--- |
| **React 19 + TypeScript + Vite** | Provides strict compile-time typing for complex REST DTOs, tournament brackets, and STOMP payloads, paired with fast HMR and lean builds. |
| **Tailwind CSS v4** | Native CSS logical-property utilities (`ms-*`, `me-*`, `start-*`, `end-*`, `rtl:*`) make full Arabic RTL layout mirroring maintainable without duplicating stylesheets. |
| **Spring Boot 3 (Java 21)** | Mature, strongly typed backend ecosystem with built-in support for stateless security chains, Bean Validation, STOMP brokers, task scheduling, and Spring Cloud Vault integration across all four microservices. |
| **PostgreSQL 15 + Hibernate ORM** | Guarantees ACID transactional integrity and relational constraints (unique friendship pairs, match slots, enrollment uniqueness, cascading deletes) under concurrent multi-user activity. |
| **Redis (Pub/Sub + Ephemeral State)** | Decouples `social-service` and `tournament-service` from `websockets-service` via lightweight Pub/Sub channels (`chat`, `friendships`, `tournaments`) while enabling instant JWT revocation and accurate multi-tab presence tracking. |
| **Nginx + ModSecurity + Vault** | Enforces defense-in-depth at the network edge (TLS termination, OWASP CRS WAF, strict security headers) and removes hardcoded credentials from code and microservice environments via per-service AppRole least-privilege policies. |

---

## Architecture & Database Schema

### System Architecture (9 Containers)

All external traffic enters exclusively through Nginx over HTTPS/WSS (`:8443`). Internal services communicate over the isolated Docker bridge network `transcendence-net`:

```mermaid
flowchart LR
    Client["Browser (HTTPS / WSS :8443)"] --> Nginx["nginx\n(TLS + OWASP ModSecurity WAF)"]

    Nginx -->|"/"| Frontend["frontend\n(React 19 + Vite :5173)"]
    Nginx -->|"/user/"| UserSvc["user-service\n(Spring Boot :8080)"]
    Nginx -->|"/social/"| SocialSvc["social-service\n(Spring Boot :8080)"]
    Nginx -->|"/tournament/"| TournSvc["tournament-service\n(Spring Boot :8080)"]
    Nginx -->|"/websockets/ws & /websockets/"| WsSvc["websockets-service\n(Spring STOMP :8080)"]

    UserSvc --> PG[("database\n(PostgreSQL 15)")]
    SocialSvc --> PG
    TournSvc --> PG

    UserSvc --> Redis[("redis\n(Pub/Sub, Blacklist, Presence)")]
    SocialSvc --> Redis
    TournSvc --> Redis
    WsSvc <--> Redis

    UserSvc --> Vault["vault\n(HashiCorp Vault KV v2 + AppRole)"]
    SocialSvc --> Vault
    TournSvc --> Vault
    WsSvc --> Vault
```

> **Note:** Nginx explicitly blocks external requests to `/social/internal` (`return 404;`) and runs OWASP ModSecurity CRS (`/etc/modsecurity.d/setup.conf`) with `MODSEC_RULE_ENGINE=On` and `ALLOWED_METHODS` configured for standard REST verbs (`GET`, `HEAD`, `POST`, `OPTIONS`, `PUT`, `DELETE`, `PATCH`).

### Microservice Data Isolation

Each microservice strictly owns its domain tables and never queries another service's tables directly. Cross-domain user references (`requester_id`, `addressee_id`, `sender_id`, `recipient_id`, `user_id`, `participant_a`, `participant_b`, `winner`) are stored as logical `BIGINT` IDs. Display metadata (names, usernames, avatars) is resolved via batched REST calls (`POST /user/batch`), and cross-service GDPR export/erasure executes through internal REST endpoints (`/internal/users/{userId}`).

### Entity-Relationship Diagram

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR name "NOT NULL"
        VARCHAR email "UNIQUE"
        VARCHAR username "UNIQUE NOT NULL"
        VARCHAR password "NULL (OAuth users)"
        VARCHAR avatar_url "NULL"
        BOOLEAN two_factor_enabled "NOT NULL DEFAULT false"
        VARCHAR two_factor_secret "NULL (encrypted)"
        VARCHAR role "USER | ADMIN, NOT NULL"
        BIGINT intra42_id "UNIQUE NULL"
    }

    FRIENDSHIPS {
        BIGINT id PK
        BIGINT requester_id "NOT NULL (logical ref -> users.id)"
        BIGINT addressee_id "NOT NULL (logical ref -> users.id)"
        VARCHAR status "PENDING | ACCEPTED, NOT NULL"
    }

    CHAT_MESSAGES {
        BIGINT id PK
        BIGINT sender_id "NOT NULL (logical ref -> users.id)"
        BIGINT recipient_id "NOT NULL (logical ref -> users.id)"
        VARCHAR content "NOT NULL"
        TIMESTAMPTZ created_at "NOT NULL"
    }

    TOURNAMENT {
        BIGINT id PK
        VARCHAR name "NOT NULL"
        VARCHAR description "NOT NULL"
        VARCHAR location "NOT NULL"
        TIMESTAMPTZ creation_event_time "NOT NULL"
        TIMESTAMPTZ inscription_event_final_time "NOT NULL"
        TIMESTAMPTZ init_event_time "NOT NULL"
        INT capacity "max 16"
    }

    TOURNAMENT_USERS {
        BIGINT id PK
        BIGINT tournament_id FK "NOT NULL"
        BIGINT user_id "NOT NULL (logical ref -> users.id)"
    }

    TOURNAMENT_MATCHES {
        BIGINT id PK
        BIGINT tournament_id FK "ON DELETE CASCADE, NOT NULL"
        INT round_number "NOT NULL"
        INT position_in_round "NOT NULL"
        BIGINT participant_a "NULL (logical ref -> users.id)"
        BIGINT participant_b "NULL (logical ref -> users.id)"
        BIGINT winner "NULL (logical ref -> users.id)"
        BIGINT next_match_id "NULL (next round match)"
    }

    POSITION {
        BIGINT id PK
        BIGINT tournament_id FK "ON DELETE CASCADE, NOT NULL"
        BIGINT user_id "NOT NULL (logical ref -> users.id)"
        INT index_place "NULL"
        INT points "NULL"
        BOOLEAN points_entered "NOT NULL DEFAULT false"
        INT points_round "NULL"
    }

    USERS ||--o{ FRIENDSHIPS : "logical ref (requester/addressee)"
    USERS ||--o{ CHAT_MESSAGES : "logical ref (sender/recipient)"
    USERS ||--o{ TOURNAMENT_USERS : "logical ref"
    TOURNAMENT ||--o{ TOURNAMENT_USERS : "has enrollments"
    TOURNAMENT ||--o{ TOURNAMENT_MATCHES : "has bracket matches"
    TOURNAMENT ||--o{ POSITION : "tracks standings"
    TOURNAMENT_MATCHES ||--o| TOURNAMENT_MATCHES : "next_match_id"
```

### Table Details & Constraints

| Table (Entity) | Owning Service | Key Constraints & Notes |
| :--- | :--- | :--- |
| `users` (`User`) | `user-service` | PK `id`; unique `email`, `username`, `intra42_id`; `role` defaults to `'USER'`; `two_factor_secret` stored encrypted. |
| `friendships` (`Friendship`) | `social-service` | PK `id`; unique pair `uk_friendship_pair (requester_id, addressee_id)`; `status` enum (`PENDING`, `ACCEPTED`). |
| `chat_messages` (`ChatMessage`) | `social-service` | PK `id`; stores persistent 1-on-1 message history ordered by `created_at`. |
| `Tournament` (`Inscription`) | `tournament-service` | PK `id`; `MAX_CAPACITY = 16`; `OneToMany` cascade/orphan removal for `participants`. |
| `tournament_users` (`InscriptionUsers`) | `tournament-service` | PK `id`; FK `tournament_id -> Tournament.id`; unique `uk_tournament_user (tournament_id, user_id)`. |
| `tournament_matches` (`Match`) | `tournament-service` | PK `id`; FK `tournament_id -> Tournament.id ON DELETE CASCADE`; unique `uk_match_slot (tournament_id, round_number, position_in_round)`. |
| `position` (`Position`) | `tournament-service` | PK `id`; FK `tournament_id -> Tournament.id ON DELETE CASCADE`; unique `uk_position_tournament_user (tournament_id, user_id)`. |

---

## Features List

| Feature | Description | Team Member(s) |
| :--- | :--- | :--- |
| **Local Auth & JWT Sessions** | Email/password sign-up and login with BCrypt hashing, Bean Validation on both client and server, and Redis JWT blacklisting on logout, password change, or role change. | `anareval`, `albmarqu` |
| **42 Intra OAuth 2.0** | Remote login/signup via 42 API using `HttpOnly`/`Secure`/`SameSite=Lax` CSRF `state` cookies and short-lived one-time Redis exchange tickets. | `anareval`, `albmarqu` |
| **TOTP Two-Factor Auth (2FA)** | Enable/disable RFC 6238 TOTP via QR code (`qrcode.react`), encrypted secret storage, and step-up verification using temporary tokens on `/user/auth/verify-2fa`. | `anareval`, `albmarqu` |
| **Password Recovery & Emails** | SMTP-based forgot/reset password flow using ephemeral tokens, plus GDPR export and account deletion confirmation emails. | `anareval`, `albmarqu` |
| **Profile & Avatar Management** | Update name/username/email/password; upload JPEG/PNG/WebP avatars validated by both MIME type and binary magic bytes; remove avatar with default fallback. | `anareval`, `albmarqu`, `aleortiz` |
| **Friends System & User Search** | Search users by username, send/cancel/accept/decline friend requests, unfriend, and receive real-time friendship event updates over WebSockets. | `aleortiz`, `anareval`, `albmarqu` |
| **Real-Time Presence Tracking** | Tracks multi-tab WebSocket sessions in Redis, broadcasting `ONLINE`, `AFK` (after 5 minutes of inactivity), and `OFFLINE` (with `lastSeen`) on `/topic/presence`. | `aleortiz`, `albmarqu` |
| **Real-Time 1-on-1 Chat** | Persistent conversation history between accepted friends with instant STOMP message delivery via Redis Pub/Sub relay (`chat` channel). | `anareval`, `aleortiz`, `albmarqu` |
| **Tournament Lifecycle & Inscriptions** | Create/edit/delete tournaments (title, description, location, registration end, start date, capacity up to 16); join/leave prior to deadline; view any user's tournaments; live updates. | `aleortiz`, `mpintor-`, `ltirado-`, `albmarqu` |
| **Automated Draw, Brackets & Rankings** | Background scheduler (`TournamentDrawScheduler`) generates random single-elimination binary trees once registration closes; admins enter round points, resolve ties, close rounds sequentially, and publish live stage/points rankings. | `mpintor-`, `ltirado-`, `anareval` |
| **Role-Based Admin Panel** | Protected `/manage` and `/settings/:id` routes restricted to `ADMIN` role: list/view/edit/delete users, grant/revoke admin privileges (preventing self-demotion or removing the last admin), delete avatars, and disable user 2FA. | `anareval`, `albmarqu`, `ltirado-` |
| **GDPR Export & Erasure** | Self-service `GET /user/me/export` aggregates profile, avatar, friends, chat messages, tournaments, and standings across all services into an emailed JSON + attachment; `DELETE /user/me` cascades erasure across microservices after username confirmation. | `anareval`, `albmarqu` |
| **i18n (ES / EN / AR) & Full RTL** | Complete Spanish, English, and Arabic translations with instant UI switcher, `localStorage` persistence, dynamic `lang`/`dir` attributes, and Tailwind logical RTL mirroring. | `albmarqu`, `anareval` |
| **Privacy Policy & Terms of Service** | Accessible `/policy` and `/terms` pages linked from the persistent global footer across public and authenticated routes. | `albmarqu` |

---

## Modules

### Summary & Point Calculation

The modules below reflect the selection documented in [`MODULES.md`](MODULES.md):

| # | Category | Module | Type | Points | Status |
| :---: | :--- | :--- | :---: | :---: | :---: |
| 1 | Web | Use a framework for both the frontend and backend | Major | 2 | Implemented |
| 2 | Web | Implement real-time features using WebSockets | Major | 2 | Implemented |
| 3 | Web | Allow users to interact with other users | Major | 2 | Implemented |
| 4 | Web | Use an ORM for the database | Minor | 1 | Implemented |
| 5 | Accessibility & i18n | Support for multiple languages (at least 3) | Minor | 1 | Implemented |
| 6 | Accessibility & i18n | Right-to-left (RTL) language support | Minor | 1 | Implemented |
| 7 | Accessibility & i18n | Support for additional browsers (2 extra) | Minor | 1 | Implemented |
| 8 | User Management | Standard user management and authentication | Major | 2 | Implemented |
| 9 | User Management | Remote authentication with OAuth 2.0 (42 Intra) | Minor | 1 | Implemented |
| 10 | User Management | Advanced permissions system | Major | 2 | Implemented |
| 11 | User Management | Complete 2FA (Two-Factor Authentication) system | Minor | 1 | Implemented |
| 12 | Cybersecurity | WAF/ModSecurity (hardened) + HashiCorp Vault | Major | 2 | Implemented |
| 13 | DevOps | Backend as microservices | Major | 2 | Implemented |
| 14 | Data & Analytics | GDPR compliance features | Minor | 1 | Implemented |
| 15 | Modules of Choice | Custom Real-World Sports Tournament & Bracket Engine | Major | 2 | Implemented |

- **Major Modules**: 8 × 2 pts = **16 pts**
- **Minor Modules**: 7 × 1 pt = **7 pts**
- **Total Claimed**: **23 points** *(14 mandatory points + up to 5 bonus points counted per evaluation rules).*

---

### Detailed Module Breakdown

#### 1. Web — Major (2 pts): Use a framework for both the frontend and backend
- **Justification**: Establishes a maintainable, type-safe, convention-driven foundation for both client and server applications.
- **Implementation**: Frontend built with **React 19** (`react-router-dom`, Context API, custom hooks, Vite, TypeScript); backend built with **Spring Boot 3.2.4** (Java 21) across four services using layered MVC (`Controller -> Service -> Repository`).
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`, `ltirado-`, `mpintor-`.

#### 2. Web — Major (2 pts): Implement real-time features using WebSockets or similar technology
- **Justification**: Live chat, friend requests, user presence, and tournament bracket updates must propagate instantaneously across connected clients without manual page refreshes.
- **Implementation**: Dedicated `websockets-service` exposing a STOMP endpoint at `/ws` (proxied via `/websockets/ws`), secured by `JwtChannelInterceptor` on STOMP frames, with 10-second heartbeats, clean connect/disconnect lifecycle handling (`PresenceEventListener`), and Redis Pub/Sub relays (`ChatRelay`, `FriendShipRelay`, `TournamentRelay`). Frontend connects via `@stomp/stompjs` in `WebSocketContext`.
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`.

#### 3. Web — Major (2 pts): Allow users to interact with other users
- **Justification**: Provides the social core linking players together inside a tournament club ecosystem.
- **Implementation**:
  - *Chat*: Persistent 1-on-1 messaging (`ChatMessageController`, `ChatMessageService`, `ChatPage`, `ChatPanel`) between friends with real-time delivery.
  - *Profiles*: Public user lookup (`GET /user/{id}`, `POST /user/batch`, `GET /user/search`) and per-user tournament listings (`GET /tournament/inscription/{id}/tournaments`).
  - *Friends*: Full friendship lifecycle (`POST /friends/request/{id}`, `accept`, `reject`, `DELETE /friends/request/{id}`, `DELETE /friends/{id}`, `list`, `requests`, `requests/send`) in `social-service` and `FriendsPage`.
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`.

#### 4. Web — Minor (1 pt): Use an ORM for the database
- **Justification**: Eliminates raw SQL boilerplate, prevents SQL injection through parameterized queries, and enforces schema mapping cleanly in Java code.
- **Implementation**: **Spring Data JPA / Hibernate** maps 7 relational entities (`User`, `Friendship`, `ChatMessage`, `Inscription`, `InscriptionUsers`, `Match`, `Position`) to **PostgreSQL 15** using `JpaRepository` interfaces, unique constraints, `@OnDelete(action = OnDeleteAction.CASCADE)`, and `@Transactional` boundaries.
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`, `ltirado-`, `mpintor-`.

#### 5. Accessibility & Internationalization — Minor (1 pt): Support for multiple languages (at least 3)
- **Justification**: Makes the platform usable by a diverse international 42 community.
- **Implementation**: Configured `i18next` and `react-i18next` (`srcs/frontend/src/i18n/index.ts`) with complete translation dictionaries for **Spanish (`es.json`)**, **English (`en.json`)**, and **Arabic (`ar.json`)**. A persistent language switcher (`Language.tsx`) updates all UI copy and saves the choice in `localStorage`.
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`, `ltirado-`, `mpintor-`.

#### 6. Accessibility & Internationalization — Minor (1 pt): Right-to-left (RTL) language support
- **Justification**: Ensures authentic, usable layout directionality for Arabic-speaking users rather than merely translating text strings.
- **Implementation**: `setDocumentDirection` dynamically toggles `document.documentElement.lang` and `document.documentElement.dir` (`"rtl"` for `ar`, `"ltr"` for `es`/`en`). Components use Tailwind CSS v4 logical spacing/positioning utilities (`ms-*`, `me-*`, `start-*`, `end-*`) and directional icon mirroring (`rtl:rotate-180`) for seamless LTR/RTL switching.
- **Team Member(s)**: `albmarqu`, `ltirado-`, `mpintor-`.

#### 7. Accessibility & Internationalization — Minor (1 pt): Support for additional browsers
- **Justification**: Guarantees consistent UX across common desktop browsers beyond the mandatory Google Chrome baseline.
- **Implementation**: Built strictly on standards-compliant web APIs (Fetch, native WebSocket/STOMP, CSS Flexbox/Grid, CSS Logical Properties) and verified across **Google Chrome** (mandatory), **Mozilla Firefox**, and **Microsoft Edge** with consistent styling and zero console warnings/errors.
- **Browser-Specific Limitations**:
  - **All supported browsers (Chrome, Firefox, Edge)**: Local deployments use a self-signed TLS certificate, so each browser prompts an initial security exception once per origin before HTTPS/WSS traffic is accepted.
  - **Mozilla Firefox**: Native `<input type="datetime-local">` date/time pickers (used in tournament creation/editing) render with Firefox's platform picker layout rather than Chromium's calendar popup, and minor scrollbar styling differs from Chrome/Edge; full functionality, validation, and RTL support remain unaffected.
  - **Google Chrome & Microsoft Edge**: Full feature and visual parity (both Chromium-based); no browser-specific functional limitations identified.
- **Team Member(s)**: `albmarqu`, `ltirado-`, `mpintor-`.

#### 8. User Management — Major (2 pts): Standard user management and authentication
- **Justification**: Provides the foundational identity, security, and profile system consumed by all other modules.
- **Implementation**: BCrypt-hashed credentials, JWT sessions with Redis revocation (`TokenBlacklistService`), profile editing (`PATCH /user/me`), password changes (`PATCH /user/change-password`), avatar upload/retrieval/deletion (`POST/GET/DELETE /user/avatar`) with MIME + binary magic-byte checks and default fallback, friend lists, and live `ONLINE` / `AFK` / `OFFLINE` presence statuses (`PresenceService`, `usePresence`).
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`.

#### 9. User Management — Minor (1 pt): Implement remote authentication with OAuth 2.0
- **Justification**: Allows 42 students to sign up and log in seamlessly with their existing campus identity.
- **Implementation**: Full **42 Intra OAuth 2.0** authorization code flow in `AuthController` and `OAuth42Service`: `GET /user/auth/42/login` issues a CSRF `state` token stored in an `HttpOnly`, `Secure`, `SameSite=Lax` cookie; `GET /user/auth/42/callback` validates the state, fetches `/v2/me` from `api.intra.42.fr`, provisions/links `intra42Id`, and redirects to `/oauth/callback?ticket=...` where the frontend exchanges a single-use Redis ticket via `POST /user/auth/42/exchange` (avoiding JWT exposure in URL query strings).
- **Team Member(s)**: `albmarqu`, `anareval`.

#### 10. User Management — Major (2 pts): Advanced permissions system
- **Justification**: Separates regular players from tournament organizers and platform moderators so sensitive operations are strictly controlled.
- **Implementation**: `UserRole` (`USER`, `ADMIN`) enforced in backend Spring Security filter chains (`/user/admin/**`, `/tournament/admin/**`, `/tournament/inscription/admin/**`) and frontend routing (`ProtectedRoute requireAdmin` guarding `/manage` and `/settings/:id`). Admins can list/inspect/edit/delete users, grant/revoke admin privileges (blocking self-demotion/self-deletion, protecting the last remaining admin, and immediately revoking affected JWTs), remove avatars, reset user 2FA, create/edit/delete tournaments, record match scores, and close tournament rounds.
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`, `ltirado-`, `mpintor-`.

#### 11. User Management — Minor (1 pt): Implement a complete 2FA (Two-Factor Authentication) system
- **Justification**: Protects accounts—especially privileged `ADMIN` accounts—against compromised passwords.
- **Implementation**: RFC 6238 TOTP implemented in `TwoFactorController` / `TwoFactorService` using `com.j256.two-factor-auth`. Secrets are encrypted at rest in PostgreSQL (`EncryptionService`). Enrollment renders an `otpauth://` QR code via `qrcode.react` (`Enable2FA.tsx`), requires a valid 6-digit code to enable or disable, and enforces step-up verification via `POST /user/auth/verify-2fa` (`TWOFAPage.tsx`) before issuing a full session JWT.
- **Team Member(s)**: `albmarqu`, `anareval`.

#### 12. Cybersecurity — Major (2 pts): Implement WAF/ModSecurity (hardened) + HashiCorp Vault for secrets
- **Justification**: Hardens the application edge against common OWASP web attacks and eliminates plaintext secrets across backend services.
- **Implementation**:
  - *Nginx + ModSecurity*: `owasp/modsecurity-crs:nginx-alpine` configured with `/etc/modsecurity.d/setup.conf`, `MODSEC_RULE_ENGINE=On`, `ALLOWED_METHODS` for REST HTTP verbs, TLSv1.2/TLSv1.3, `server_tokens off`, HSTS, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy`, and `/social/internal` blocking.
  - *HashiCorp Vault*: Automated startup bootstrap (`srcs/vault/script/initVault.sh`) initializes and unseals Vault with keys stored on an isolated Docker volume (`VaultKeys`), enables KV v2 (`secret/`), populates per-service secrets, and creates least-privilege **AppRole** read-only policies (`secret/data/<service>`). Each Spring Boot service authenticates via mounted `role_id`/`secret_id` files using `spring-cloud-starter-vault-config`.
- **Team Member(s)**: `aleortiz`, `anareval`.

#### 13. DevOps — Major (2 pts): Backend as microservices
- **Justification**: Decouples independent functional domains so stateful WebSocket connections, authentication, social features, and tournament logic remain isolated and maintainable.
- **Implementation**: Four single-responsibility Spring Boot services deployed as independent containers behind the Nginx reverse proxy:
  1. `user-service` — identity, JWT, OAuth 42, 2FA, avatars, emails, admin CRUD, GDPR orchestration.
  2. `social-service` — friendships and persistent 1-on-1 chat.
  3. `tournament-service` — tournaments, inscriptions, automatic draws, brackets, scoring, rankings.
  4. `websockets-service` — STOMP WebSocket broker, Redis Pub/Sub event relays, and presence tracking.
  Inter-service communication uses REST (`InternalUserDataClient`) and Redis Pub/Sub channels.
- **Team Member(s)**: `aleortiz`, `anareval`, `mpintor-`.

#### 14. Data and Analytics — Minor (1 pt): GDPR compliance features
- **Justification**: Grants users transparent access, portability, and deletion rights over their personal data stored across microservices.
- **Implementation**:
  - *Data Export (`GET /user/me/export`)*: `user-service` gathers profile + avatar bytes and calls internal endpoints on `social-service` and `tournament-service` to aggregate friendships, chat messages, tournament enrollments, and positions, emailing a structured JSON export plus avatar attachment.
  - *Right to Erasure (`DELETE /user/me`)*: Requires explicit username confirmation, exports data first, deletes avatar files and user records, cascades deletion across `social-service` and `tournament-service` (preserving bracket integrity), revokes active JWTs via Redis, and sends a confirmation email.
- **Team Member(s)**: `albmarqu`, `anareval`.

#### 15. Modules of Choice — Major (2 pts) *(or Minor — 1 pt)*: Custom Real-World Sports Tournament & Bracket Engine
- **Why we chose this module**: Because Transcendencitos focuses on organizing real-world physical sports tournaments (e.g., club tennis competitions) instead of hosting an embedded browser video game, the standard Gaming tournament module (which strictly requires an in-browser game) did not apply. Designing a dedicated real-world competition engine forms the core domain pillar of our application.
- **Technical challenges addressed**:
  - *Race-condition-free scheduled draws*: `TournamentDrawScheduler` runs periodically (default 60s) and triggers `drawAndInitialize` inside transactions catching `DataIntegrityViolationException` so concurrent instances cannot duplicate brackets.
  - *Automated 16-player single-elimination binary tree*: Constructs `Match` slots linked via `nextMatchId` with `roundNumber` and `positionInRound` across 4 rounds (Round of 16 through Final), automatically cancelling tournaments that close below 16 participants and advancing walkovers if a drawn participant is removed via GDPR erasure.
  - *Sequential round closure & scoring integrity*: Validates submitted points per round, blocks progression on ties or pending scores (`TIE`, `POINTS_PENDING`, `PREVIOUS_ROUND_OPEN`), and supports partial/full round closures.
  - *Multi-criteria ranking computation*: Combines highest elimination stage reached with cumulative points to compute accurate standings (`TournamentReadService`).
  - *Real-time synchronization & GDPR cleanup*: Publishes live events through Redis (`tournaments` channel -> `TournamentRelay`) and handles cascading participant removal during GDPR account deletions.
- **How it adds value to the project**: Transforms Transcendencitos from a generic social app into an end-to-end competitive club platform unifying identity, role-based administration, real-time notifications, interactive visual brackets, and live rankings.
- **Why it deserves Major module status (2 points)**: Comprises an entire dedicated microservice (`tournament-service`) with 4 relational tables, 15+ REST endpoints across public, user, admin, and internal controllers, background scheduling, state-machine validation, real-time WebSocket updates, and multiple interactive frontend views (`TournamentsPage`, `TournamentPanel`, `NewTournament`, `TournamentRankingPage`).
- **Team Member(s)**: `albmarqu`, `aleortiz`, `anareval`, `ltirado-`, `mpintor-`.

---

## Individual Contributions

### `anareval` — Project Manager, Backend & DevOps
- **Contributions**: Designed the monorepo microservices structure and security architecture; implemented `user-service` end-to-end (registration, login, JWT + Redis blacklist, profile & magic-byte-validated avatar uploads, password recovery, SMTP emailing, 42 Intra OAuth 2.0 with CSRF cookie + one-time ticket, TOTP 2FA with encrypted secrets, admin CRUD/privilege endpoints); authored HashiCorp Vault initialization/unseal/AppRole scripts (`srcs/vault/script/initVault.sh`); built cross-service GDPR JSON export and cascading account deletion; contributed chat persistence, internal routes, i18n presence strings, and tournament ranking/deletion refinements.
- **Challenges & Solutions**: Orchestrating startup sequencing so Spring Boot services only fetch secrets once Vault is initialized, unsealed, and has generated AppRole credentials (solved via Docker healthchecks and isolated volumes); implementing cross-service GDPR deletion without cross-database foreign keys (solved via internal REST endpoints blocked externally at Nginx and transactionally sequenced cleanup with Redis token revocation).

### `albmarqu` — Product Owner & Lead Frontend Developer
- **Contributions**: Defined product flows and UX backlog; led the React 19 + TypeScript + Tailwind CSS v4 frontend architecture; implemented authentication pages (`LoginPage`, `RegisterPage`, `TWOFAPage`, `OAuthCallbackPage`, `ResetPasswordPage`, `ChangePasswordPage`), settings & 2FA enrollment UI (`SettingsPage`, `Enable2FA`, `DeleteAccount`), social views (`FriendsPage`, `ChatPage`, `ChatPanel`), admin management views (`AdminPage`, `UserSettingsPage`), global `Header`/`Footer`, legal pages (`PrivacyPage`, `TermsPage`), full 3-language `i18next` setup (`es`, `en`, `ar`), and complete RTL layout mirroring.
- **Challenges & Solutions**: Achieving seamless Arabic RTL mirroring across complex navigation bars, dropdowns, forms, and directional icons without breaking LTR layouts (solved by refactoring to Tailwind v4 logical properties `ms-*`/`me-*`/`start-*`/`end-*` and dynamic `dir`/`lang` updates); keeping auth state consistent across normal login, 2FA step-up tokens, and 42 OAuth callbacks.

### `aleortiz` — Tech Lead, Backend & Infrastructure Developer
- **Contributions**: Built `websockets-service` (STOMP broker config, `JwtChannelInterceptor`, Redis Pub/Sub listener config, `ChatRelay`, `FriendShipRelay`, `TournamentRelay`, `PresenceService`, `PresenceEventListener`, `PresenceScheduler`); implemented `social-service` friendship endpoints and real-time event bridges; built initial tournament inscription endpoints and date/edit guards; configured Nginx TLS, OWASP ModSecurity CRS (`MODSEC_RULE_ENGINE` / `ALLOWED_METHODS`), and Docker Compose healthchecks/networking.
- **Challenges & Solutions**: Authenticating WebSocket connections reliably without exposing tokens in query parameters (solved via `JwtChannelInterceptor` verifying JWTs on STOMP `CONNECT` frames); tracking online/AFK/offline status accurately across multiple open browser tabs (solved by storing per-user session ID sets and activity timestamps in Redis); resolving false-positive ModSecurity blocks on REST `PUT`/`DELETE`/`PATCH` methods via CRS `ALLOWED_METHODS` configuration (rule `900200`).

### `mpintor-` — Backend Developer (Tournament Engine)
- **Contributions**: Architected and refactored `tournament-service` core logic: entities (`Match`, `Position`, `Inscription`, `InscriptionUsers`) with cascade deletion rules; `TournamentDrawScheduler` for automatic bracket generation; `TournamentDrawService`, `TournamentPointsService`, `TournamentPointsEditService`, `TournamentResultService`, `TournamentStateService`, `TournamentRankingService`, and `TournamentReadService`; `AdminTournamentController` and `TournamentQueryController`; split record DTOs aligned with `RESPONSES.md`.
- **Challenges & Solutions**: Avoiding duplicate bracket generation when scheduled draw jobs overlap (solved via idempotent checks and catching `DataIntegrityViolationException` as concurrent-draw info logs); preventing inconsistent tournament states during partial round closures (solved by validating prior-round completion, tie detection, and pending score flags before advancing winners to `nextMatchId`).

### `ltirado-` — Full-Stack Developer (Tournament UI, Brackets & Rankings)
- **Contributions**: Built and refined the tournament frontend experience: `TournamentRankingPage`, bracket visualization and centering, round-by-round point submission sending only active participants in the open round, phase-closure UX feedback, inscription date and capacity validations, username resolution inside brackets, admin route protection, and error-handling improvements across tournament views.
- **Challenges & Solutions**: Keeping visual bracket trees, cumulative round points, and server-side state synchronized as admins enter scores or close phases (solved by normalizing participant lookup IDs, extracting strict TypeScript types, and reloading authoritative server state after each mutation).

---

## Instructions

### Prerequisites

- **Docker Engine** (`>= 24.0`)
- **Docker Compose** (`v2.20+`)
- **GNU `make`** and **Git**
- Available TCP port **`8443`**
- Supported modern browser: **Google Chrome** (latest stable), **Mozilla Firefox**, or **Microsoft Edge**

### Step 1: Clone the Repository

```bash
git clone https://github.com/Ajesusau/ft_transcendence
cd ft_transcendence
```

### Step 2: Configure Environment Variables

Copy the example environment file and fill in your values (`srcs/.env` is ignored by Git):

```bash
cp srcs/.env.example srcs/.env
```

| Variable | Description |
| :--- | :--- |
| `POSTGRES_USER` | PostgreSQL database username |
| `POSTGRES_PASSWORD` | PostgreSQL database password |
| `POSTGRES_DB` | PostgreSQL database name |
| `REDIS_PASSWORD` | Password used to protect the Redis server |
| `JWT_PASSWORD` | Secret key for HMAC-SHA256 JWT signing (use a strong string of at least 32 characters) |
| `ENCRYPTER_PASSWORD` | Password used to encrypt sensitive fields (such as TOTP 2FA secrets) |
| `ENCRYPTER_SALTHEX` | Hexadecimal salt paired with `ENCRYPTER_PASSWORD` |
| `INTRA42_UID` | OAuth 2.0 Client UID from your 42 Intra application *(required for 42 login)* |
| `INTRA42_SECRET` | OAuth 2.0 Client Secret from your 42 Intra application *(required for 42 login)* |
| `INTRA42_REDIRECT` | OAuth callback URL (e.g., `https://localhost:8443/user/auth/42/callback`) |
| `EMAIL_SENDER_USERNAME` | SMTP sender email address *(required for password reset & GDPR emails)* |
| `EMAIL_SENDER_PASSWORD` | SMTP password / app password |
| `APP_NAME` | Display name used in emails and application metadata (default: `Transcendencitos`) |
| `APP_URL` | Base public HTTPS URL of the app (e.g., `https://localhost:8443`) |
| `ADMIN_EMAIL` | Bootstrap administrator email created on initial startup |
| `ADMIN_USERNAME` | Bootstrap administrator username |
| `ADMIN_PASSWORD` | Bootstrap administrator password |
| `ADMIN_NAME` | Bootstrap administrator display name |

At startup, the `vault` container ingests `srcs/.env`, stores each service's secrets in KV v2, and issues isolated AppRole credentials so the Spring Boot microservices never read `.env` directly.

### Step 3: Build and Run (Single Command)

From the repository root:

```bash
make
```

This builds and starts all 9 containers (`database`, `redis`, `vault`, `user-service`, `social-service`, `tournament-service`, `websockets-service`, `frontend`, and `nginx`).

#### Available `Makefile` Targets

| Command | Action |
| :--- | :--- |
| `make` / `make all` | Build and start all services in detached mode (`docker compose up -d --build`) |
| `make safe` | Build and start sequentially (`COMPOSE_PARALLEL_LIMIT=1`) — recommended on low-memory machines |
| `make debug` | Build and start in foreground with live logs |
| `make down` | Stop and remove containers (preserves volumes/data) |
| `make new` | Run `down` followed by `all` |
| `make clean` | Stop containers and prune unused Docker resources |
| `make fclean` | Stop containers, remove **all** volumes and containers, and prune Docker cache |
| `make re` | Full clean rebuild (`fclean` + `all`) |

### Step 4: Access the Application

1. Open **`https://localhost:8443`** in your browser *(or `https://trans.42.fr:8443` if mapped to `127.0.0.1` in `/etc/hosts`)*.
2. Accept the browser security warning for the locally generated self-signed TLS certificate (`nginx` creates it automatically during image build).
3. Verify gateway health at any time with:
   ```bash
   curl -k https://localhost:8443/healthz
   # Expected output: ok
   ```
4. Register a new account, sign in with **42 Intra OAuth** (if configured), or log in with the bootstrap `ADMIN_EMAIL` / `ADMIN_PASSWORD` credentials defined in `srcs/.env`.

> **Known Limitations & Browser Notes:**
> - **Self-signed TLS certificate (Chrome, Firefox, Edge)**: Local deployments generate a self-signed certificate at build time, so all supported browsers require accepting a one-time security exception before loading HTTPS/WSS connections.
> - **Browser-specific UI rendering**: **Mozilla Firefox** renders native `<input type="datetime-local">` controls (tournament scheduling forms) and scrollbars differently from Chromium-based browsers (**Google Chrome** and **Microsoft Edge**); all features, form validations, WebSockets, and RTL layouts work identically across all three browsers.
> - **External credentials**: 42 Intra OAuth 2.0 and SMTP email flows (password reset, GDPR export, and deletion confirmation) require valid credentials in `srcs/.env` and matching redirect URIs (including `:8443`) registered in the 42 Intra portal.

---

## Resources & AI Usage

### Classic References & Documentation

- [Spring Boot 3.2 Reference Documentation](https://docs.spring.io/spring-boot/docs/3.2.4/reference/html/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Cloud Vault Documentation](https://docs.spring.io/spring-cloud-vault/reference/)
- [Spring Data JPA & Hibernate ORM](https://docs.spring.io/spring-data/jpa/reference/)
- [PostgreSQL 15 Documentation](https://www.postgresql.org/docs/15/)
- [Redis Pub/Sub Documentation](https://redis.io/docs/latest/develop/interact/pubsub/)
- [STOMP Protocol Specification](https://stomp.github.io/) & [`@stomp/stompjs`](https://stomp-js.github.io/stomp-websocket/)
- [React 19 Documentation](https://react.dev/) & [Vite Guide](https://vite.dev/guide/)
- [Tailwind CSS v4 Documentation](https://tailwindcss.com/docs)
- [`i18next` & `react-i18next` Documentation](https://react.i18next.com/)
- [HashiCorp Vault AppRole Auth Method](https://developer.hashicorp.com/vault/docs/auth/approle)
- [OWASP ModSecurity Core Rule Set (CRS)](https://coreruleset.org/docs/)
- [42 Intra API & OAuth 2.0 Guide](https://api.intra.42.fr/apidoc/guides/web_application_flow)
- [RFC 6238 — TOTP: Time-Based One-Time Password Algorithm](https://datatracker.ietf.org/doc/html/rfc6238)
- [GDPR (EU 2016/679) — Articles 15, 17, and 20](https://gdpr-info.eu/)

### AI Usage Disclosure

In accordance with the 42 curriculum requirements, AI tools were used responsibly as an assistant during development for the following specific tasks:

- **Architecture & DevOps Research**: Consulting best-practice patterns for HashiCorp Vault AppRole initialization scripts, Spring Cloud Vault integration, Redis Pub/Sub-to-STOMP event relay design, and OWASP ModSecurity CRS rule configuration (e.g., allowing REST HTTP verbs via `ALLOWED_METHODS` / rule `900200`).
- **Debugging & Troubleshooting**: Diagnosing Nginx TLS WebSocket upgrade headers, Spring Security filter ordering, Hibernate lazy-loading/cascade deletion edge cases, and strict TypeScript typing issues.
- **Internationalization & Documentation**: Drafting initial Arabic (`ar`) translation keys for review alongside RTL layout verification, structuring internal documentation ([`ARCHITECTURE.md`](ARCHITECTURE.md), [`RESPONSES.md`](RESPONSES.md)), and assisting in drafting and formatting this `README.md`.

All application logic, security mechanisms, database schemas, and UI components were implemented, reviewed through Pull Requests, tested, and understood by the team members.
