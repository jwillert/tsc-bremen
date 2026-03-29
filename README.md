# TSC Bremen App — "Der Geräteraum"

A web application for managing and monitoring diving equipment status at **Tauchsportclub Bremen** (TSC Bremen Diving Club). It tracks tank counts across three areas and storage tank pressure in real time.

---

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Database](#database)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Deployment](#deployment)
- [API Endpoints](#api-endpoints)

---

## Overview

The app provides a dashboard to:

- Track the number of tanks in three sections:
  - **Foyer** (entrance area)
  - **Compressor Room** (Kompressorraum)
  - **Compressor** (Kompressor)
- Monitor and update **storage tank pressure** (Speichertank-Druck)
- Increment and decrement tank counts with boundary protection (0–10 per section)

The frontend uses **HTMX** for dynamic interactions without a full-page reload — no JavaScript framework needed.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.3.10 (JVM 21) |
| Web Framework | Ktor 3.4.1 |
| Frontend | HTMX 2.0.4, DaisyUI, Tailwind CSS |
| HTML Templating | kotlinx-html DSL |
| Database | PostgreSQL (via Exposed ORM 1.1.1) |
| Migrations | Flyway 12.0.3 |
| Dependency Injection | Koin 3.5.3 |
| Build System | Gradle (Kotlin DSL) |
| Testing | Kotest 6.1.7, MockK 1.14.9, Ktor test-host |
| Containerization | Docker, Kubernetes, Helm |

---

## Architecture

The application follows **Hexagonal Architecture** (Ports & Adapters) with **Domain-Driven Design** principles:

```
┌─────────────────────────────────────────────────────┐
│                  Infrastructure                      │
│  ┌─────────────────┐     ┌────────────────────────┐ │
│  │  Web (Input)     │     │  Persistence (Output)  │ │
│  │  Ktor Routes     │     │  Exposed + PostgreSQL  │ │
│  │  HTMX Components │     │  ExposedRepository     │ │
│  └────────┬────────┘     └───────────┬────────────┘ │
│           │                          │               │
│  ┌────────▼──────────────────────────▼────────────┐ │
│  │              Application Layer                  │ │
│  │   FillingStationService  +  Repository Port     │ │
│  └────────────────────┬───────────────────────────┘ │
│                       │                              │
│  ┌────────────────────▼───────────────────────────┐ │
│  │                Domain Layer                     │ │
│  │  FillingStation  TankCount  TankPressure        │ │
│  │  FillingStationTankSection  FillingStationId    │ │
│  └────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

**Layers:**
- **Domain** — Pure business logic, value objects, aggregate root. No framework dependencies.
- **Application** — Orchestrates domain logic via service + repository port interface.
- **Infrastructure** — Web routes/templates (input adapter), PostgreSQL persistence (output adapter), Koin DI wiring.

---

## Project Structure

```
tsc-bremen-app/
├── server/                                 # Main application module
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/de/tscbremen/dergeraet/
│   │   │   │   ├── Application.kt                  # Entry point
│   │   │   │   ├── core/
│   │   │   │   │   ├── database/DatabaseConfig.kt
│   │   │   │   │   ├── infra/database/DatabaseFactory.kt
│   │   │   │   │   └── plugins/Routing.kt
│   │   │   │   └── fillingstation/                 # Main domain module
│   │   │   │       ├── domain/                     # Entities & value objects
│   │   │   │       │   ├── FillingStation.kt
│   │   │   │       │   ├── FillingStationId.kt
│   │   │   │       │   ├── FillingStationTankSection.kt
│   │   │   │       │   ├── TankCount.kt
│   │   │   │       │   └── TankPressure.kt
│   │   │   │       ├── application/
│   │   │   │       │   ├── port/FillingStationRepository.kt
│   │   │   │       │   └── service/FillingStationService.kt
│   │   │   │       └── infra/
│   │   │   │           ├── adapter/input/web/
│   │   │   │           │   ├── routes/FillingStationRoutes.kt
│   │   │   │           │   └── components/         # HTML components (DSL)
│   │   │   │           ├── adapter/output/persistence/
│   │   │   │           │   ├── FillingStationTable.kt
│   │   │   │           │   └── ExposedFillingStationRepository.kt
│   │   │   │           └── di/FillingStationModule.kt
│   │   │   └── resources/
│   │   │       ├── application.conf                # Ktor configuration
│   │   │       ├── logback.xml
│   │   │       └── static/css/                     # Compiled Tailwind CSS
│   │   └── test/                                   # Unit + integration tests
│   └── migrations/
│       └── V1__initial.sql                         # Flyway schema migration
├── infrastructure/                         # Kubernetes + Helm deployment
│   └── helm/
│       ├── server-chart/                   # Ktor app Helm chart
│       └── database-chart/                 # PostgreSQL (CloudNativePG) chart
├── build.gradle.kts                        # Root build config
├── settings.gradle.kts
└── gradle.properties
```

---

## Getting Started

### Prerequisites

- **JDK 21**
- **Gradle** (or use `./gradlew`)
- **PostgreSQL** running locally (or via Docker)
- **Node.js** (optional, only needed to rebuild Tailwind CSS)

### Initialize Gradle credentials

The project uses a private Gradle plugin repository. Run the initialization script once:

```bash
./.devcontainer/scripts/initialize_gradle_credentials.sh
```

### Start a local PostgreSQL instance

```bash
docker run -d \
  --name tsc-postgres \
  -e POSTGRES_DB=tsc_bremen \
  -e POSTGRES_USER=tsc_bremen \
  -e POSTGRES_PASSWORD=tsc_bremen_pw \
  -p 5432:5432 \
  postgres:15
```

---

## Configuration

The application is configured via `server/src/main/resources/application.conf` and can be overridden with environment variables:

| Environment Variable | Default | Description |
|---|---|---|
| `PORT` | `8080` | HTTP server port |
| `DB_URL` | `jdbc:postgresql://localhost:5432/tsc_bremen` | JDBC connection URL |
| `DB_USER` | `tsc_bremen` | Database username |
| `DB_PASSWORD` | `tsc_bremen_pw` | Database password |
| `DB_POOL_SIZE` | (default) | Connection pool size |

---

## Database

The database schema is managed by **Flyway**. Migrations are located in `server/migrations/`.

**Schema:**

```sql
CREATE TABLE filling_station (
    id                         VARCHAR(36) PRIMARY KEY,
    foyer_tank_count           INTEGER NOT NULL DEFAULT 0,
    compressor_room_tank_count INTEGER NOT NULL DEFAULT 0,
    compressor_tank_count      INTEGER NOT NULL DEFAULT 0,
    storage_tank_pressure      INTEGER NOT NULL DEFAULT 0
);
```

A single row with `id = 'default'` is used to store the current state.

Migrations run automatically on application startup. To run them manually:

```bash
./gradlew :server:flywayMigrate
```

---

## Running the Application

### Development mode

```bash
./gradlew :server:runDev
```

The server starts at [http://localhost:8080](http://localhost:8080).

### Production build

```bash
./gradlew :server:build
java -jar server/build/libs/server.jar
```

---

## Testing

```bash
./gradlew :server:test
```

**Test coverage:**

| Layer | Tests |
|---|---|
| Domain | `FillingStationTest`, `FillingStationTankSectionTest` |
| Application | `FillingStationServiceTest` |
| Web routes | `FillingStationRoutesTest` (Ktor test-host + MockK) |
| HTML components | `TankSectionCardTest`, `PressureCardTest` |
| Config | `DatabaseConfigTest` |

Tests use **Kotest** with `DescribeSpec` style and **MockK** for mocking.

---

## Deployment

The application is deployed to **Kubernetes** using **Helm** charts.

### Environments

| Environment | Description |
|---|---|
| `local` | Local Kubernetes cluster via `kind` |
| `prod` | Production cluster |

### Helm Charts

**Server chart** (`infrastructure/helm/server-chart`):
- Deploys the Ktor application
- Flyway migration runs as a Kubernetes init container
- Reads DB credentials from Kubernetes secrets
- Image: `ghcr.io/jwillert/tsc-bremen/server:latest`

**Database chart** (`infrastructure/helm/database-chart`):
- Deploys a **CloudNativePG** PostgreSQL cluster
- 2 replicas with 10Gi persistent storage
- Credentials stored in Kubernetes secrets

### Deploy to local (kind)

```bash
./gradlew :infrastructure:helmInstall -Penv=local
```

### Deploy to production

```bash
./gradlew :infrastructure:helmInstall -Penv=prod
```

### Build & push Docker images

```bash
# Build and push main server image (via JIB)
./gradlew :server:jibDockerBuild

# Build and push Flyway migration image
./gradlew :server:pushFlywayImage
```

---

## API Endpoints

| Method | Path | Description | Response |
|---|---|---|---|
| `GET` | `/` | Dashboard — current station state | Full HTML page |
| `POST` | `/filling-station/{section}/increment` | Increment tank count for section | Partial HTML (HTMX) |
| `POST` | `/filling-station/{section}/decrement` | Decrement tank count for section | Partial HTML (HTMX) |
| `POST` | `/filling-station/pressure` | Update storage tank pressure | Partial HTML (HTMX) |
| `GET` | `/health` | Health check | `200 OK` |

**Valid `{section}` values:** `foyer`, `compressor-room`, `compressor`

**Business rules:**
- Tank count minimum: `0`
- Tank count maximum: `10` per section
- Pressure: any non-negative integer (bar)
