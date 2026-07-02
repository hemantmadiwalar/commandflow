# Device Service

A Spring Boot service for device registration and management, built with REST APIs, PostgreSQL persistence, Flyway migrations, Spring Boot Actuator, and GitHub Actions CI.

## Project Overview

Device Service provides CRUD operations for devices, including registration, lookup, update, and deletion. The service supports filtering and paging for device listings and exposes production-ready observability endpoints through Spring Boot Actuator.

## Technologies Used

- Java 21
- Spring Boot 3.5.15
- Spring Web
- Spring Data JPA
- Spring Boot Validation
- Spring Boot Actuator
- Flyway Database Migration
- PostgreSQL
- Lombok
- Springdoc OpenAPI
- JUnit 5 / Mockito
- GitHub Actions CI
- Docker / Docker Compose

## Architecture

- `controller` - REST request handling
- `service` - business logic and validation
- `repository` - JPA data access
- `entity` - domain model
- `dto` - request and response payloads
- `config` - centralized application and exception configuration

## Setup Instructions

### Prerequisites

- Java 21
- Maven
- Docker (optional)
- PostgreSQL (optional if not using Docker)

### Run Locally

1. Configure database environment variables if needed:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/commandflow
export DB_USERNAME=postgres
export DB_PASSWORD=root
export SPRING_PROFILES_ACTIVE=dev
```

On Windows PowerShell use:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/commandflow'
$env:DB_USERNAME = 'postgres'
$env:DB_PASSWORD = 'root'
$env:SPRING_PROFILES_ACTIVE = 'dev'
```

2. Build and start the application:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

On Windows use:

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### Running with Docker

Build image:

```bash
docker build -t device-service .
```

Start services using Docker Compose:

```bash
docker compose up -d
```

Stop services:

```bash
docker compose down
```

## Profiles

- `dev` - development profile with Flyway migrations, SQL logging enabled, and local-friendly configuration.
- `prod` - production profile with Flyway migrations, reduced SQL output, and explicit actuator endpoint exposure.

Both profiles use database migrations instead of Hibernate schema auto-update.

Activate a profile by setting:

```bash
export SPRING_PROFILES_ACTIVE=dev
```

or

```bash
export SPRING_PROFILES_ACTIVE=prod
```

## Actuator Endpoints

The application exposes the following production-safe actuator endpoints:

- `/actuator/health` - health status for orchestration and monitoring
- `/actuator/info` - build and application metadata
- `/actuator/metrics` - runtime metrics for performance monitoring

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/devices` | Register a new device |
| GET | `/api/v1/devices` | List devices with pagination and filters |
| GET | `/api/v1/devices/{deviceId}` | Get device details by ID |
| PUT | `/api/v1/devices/{deviceId}` | Update existing device |
| DELETE | `/api/v1/devices/{deviceId}` | Delete a device |

## Swagger/OpenAPI

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

## CI Workflow

GitHub Actions CI is configured in `.github/workflows/ci.yml` and runs on push and pull requests to `main`. It checks out the code, sets up JDK 21, caches Maven dependencies, and runs `mvn -B clean test`.

## Project Structure

```
src/main/java/com/hemant/commandflow/device
  controller/
  dto/
  entity/
  enums/
  exception/
  mapper/
  repository/
  service/
  config/
src/main/resources
  db/migration/
  application.yml
  application-dev.yml
  application-prod.yml
```

## Sample Requests

Register a device:

```bash
curl -X POST http://localhost:8080/api/v1/devices \
  -H "Content-Type: application/json" \
  -d '{
    "deviceId": "dev-001",
    "deviceName": "Living Room TV",
    "deviceType": "SMART_TV",
    "firmwareVersion": "1.0.0",
    "ipAddress": "192.168.1.10"
  }'
```

Get a device:

```bash
curl http://localhost:8080/api/v1/devices/dev-001
```

Response:

```json
{
  "id": 1,
  "deviceId": "dev-001",
  "deviceName": "Living Room TV",
  "deviceType": "SMART_TV",
  "firmwareVersion": "1.0.0",
  "ipAddress": "192.168.1.10",
  "status": "ONLINE",
  "createdAt": "2026-07-01T12:00:00",
  "updatedAt": "2026-07-01T12:00:00"
}
```
