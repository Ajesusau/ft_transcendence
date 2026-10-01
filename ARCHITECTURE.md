
# Arquitectura Global y Estándares - ft_transcendence

Este documento define la estructura técnica del monorepo, el ecosistema de microservicios y los estándares de desarrollo para el proyecto `ft_transcendence`.

---

## 1. Macro-Arquitectura (El Monorepo)

El proyecto utiliza una arquitectura de microservicios backend desarrollados en Java (Spring Boot) y un frontend en TypeScript. Todo el ecosistema está contenerizado y orquestado mediante Docker Compose.

```text
ft_transcendence/
├── docker-compose.yml       # Orquestador principal de todos los contenedores
├── .env                     # Variables de entorno globales (NO subir a Git)
├── frontend/                # Aplicación cliente (TypeScript)
│   └── Dockerfile
└── backend/                 # Ecosistema de Microservicios (Spring Boot)
    ├── user-service/        # Gestión de identidades, perfiles y autenticación (JWT)
    ├── chat-service/        # Mensajería en tiempo real
    ├── tournament-service/  # Lógica de emparejamiento, partidas y torneos
    └── community-service/   # Foros, amigos y bloqueos



---

##  2. Ecosistema de Base de Datos

* **Motor:** PostgreSQL.
* **Aislamiento:** Cada microservicio es dueño exclusivo de sus datos. El `user-service` no puede leer directamente la base de datos del `chat-service`. Si necesitan datos de otro módulo, deben comunicarse mediante peticiones de red (API REST o mensajería).
* **ORM:** Se utiliza Spring Data JPA (Hibernate) con `ddl-auto=update` para la generación automática del esquema en entornos de desarrollo.
* **Seguridad:** Las credenciales de base de datos nunca se escriben en el código. Se inyectan mediante el archivo `.env`/`vault` hacia el `application.properties` de cada servicio.

---

##  3. Arquitectura Interna de cada Microservicio

Todo microservicio en la carpeta `/backend` debe respetar un **Diseño por Capas (Layered Architecture)** para garantizar la separación de responsabilidades y evitar el código espagueti.

```text
src/main/java/com/ft_transcendence/nombre_microservicio/
├── config/       # Ajustes globales (Seguridad, CORS, JWT, WebSockets)
├── controller/   # API REST: Puertas de entrada HTTP (@RestController)
├── dto/          # Data Transfer Objects: Moldes para enviar/recibir datos del frontend
├── entity/       # Modelos exactos de la tabla en PostgreSQL (@Entity)
├── exception/    # Interceptores de errores globales (@ControllerAdvice)
├── repository/   # Interfaces de conexión a la BBDD (JpaRepository)
└── service/      # Cerebro: Lógica de negocio y reglas del juego (@Service)

```

### Reglas Estrictas de Flujo

1. **Flujo unidireccional:** `Controller` ➔ `Service` ➔ `Repository`.
2. **Cero saltos:** Un `Controller` jamás debe invocar a un `Repository`.
3. **Encapsulamiento DTO:** Nunca se debe devolver una `Entity` completa al frontend. Siempre se deben filtrar los datos a través de un `DTO` (ej. enviar `UserResponseDto` en lugar de `User` para no exponer contraseñas encriptadas).

---
