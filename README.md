# Secure Grant Management Portal

A secure, multi-role web backend application for managing funding opportunities and grant applications. This portal implements a robust Role-Based Access Control (RBAC) system, integrates Google OAuth 2.0 third-party authentication, utilizes JSON Web Tokens (JWT) for stateless sessions, and includes Redis-based caching, all structured using the Model-View-Controller (MVC) software design pattern.

---

## Technical Stack
- **Core Framework**: Java 8 / Spring Boot 2.7.x
- **Security**: Spring Security (JWT authentication + RBAC)
- **Database**: PostgreSQL (JPA / Hibernate)
- **Cache**: Redis
- **Containerization**: Docker & Docker Compose
- **Testing**: JUnit 5 + Mockito + Jacoco (Test Coverage)

---

## Project Structure
```
├── .env.example             # Template for environment variables
├── PROJECT_PLAN.md          # Agile planning documentation
├── README.md                # Project documentation
├── docker-compose.yml       # Docker compose orchestration
├── Dockerfile               # Multi-stage Docker build recipe
├── pom.xml                  # Maven project configuration
├── src/
│   ├── main/
│   │   ├── java/com/portal/grant/
│   │   │   ├── GrantPortalApplication.java   # App entry point
│   │   │   ├── config/                       # Security & Redis config
│   │   │   ├── controllers/                  # REST Controllers (MVC Controllers)
│   │   │   ├── models/                       # JPA Entities (MVC Models)
│   │   │   ├── repositories/                 # JPA Repositories
│   │   │   ├── security/                     # JWT filter & Token Provider
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── JwtTokenProvider.java
│   │   │   ├── services/                     # Business logic layer
│   │   │   └── utils/
│   │   │       └── DatabaseSeeder.java       # Database initializer
│   │   └── resources/
│   │       └── application.properties        # Application configuration
│   └── test/                                 # Unit & Integration tests
```

---

## Quick Start (Docker Compose)

### Prerequisites
Make sure you have [Docker Desktop](https://www.docker.com/products/docker-desktop) installed and running on your system.

### Running the application
1. Create a `.env` file from the example:
   ```bash
   cp .env.example .env
   ```
2. Build and start all services (App, Postgres Database, Redis Cache):
   ```bash
   docker-compose up --build
   ```
3. Once starting up:
   - The PostgreSQL database is automatically created and seeded.
   - The Redis caching service is booted.
   - The Spring Boot application starts listening on port `8080`.
   - Healthcheck will monitor the services.

---

## Database Seeding & Admin Credentials

On startup, the system automatically checks for the existence of roles and a default admin user, creating them if not found:
- **Roles Seeded**: `ADMIN`, `GRANTOR`, `GRANTEE`
- **Default Admin Account**:
  - **Email**: `admin@grantportal.com`
  - **Password**: `AdminPassword123!`
  - **Assigned Role**: `ADMIN`

---

## API Endpoints

### 1. Authentication
* **Register Local Account**: `POST /api/auth/register`
  - Body: `{ "name": "Name", "email": "user@example.com", "password": "securepassword" }`
  - Response (201): `{ "id": 1, "name": "Name", "email": "user@example.com" }`
* **Login Local Account**: `POST /api/auth/login`
  - Body: `{ "email": "user@example.com", "password": "securepassword" }`
  - Response (200): `{ "accessToken": "<JWT_STRING>" }`
* **Google OAuth Login**: `GET /api/auth/google`
  - Redirects user to Google authorization screen.
* **Google OAuth Callback**: `GET /api/auth/google/callback?code=...`
  - Processes the authorization code, exchanges it, signs in/creates the user, and issues a JWT token.
  - Response (200): `{ "accessToken": "<JWT_STRING>" }`

### 2. User Administration (Admin Only)
* **Assign Role to User**: `POST /api/users/{userId}/roles`
  - Headers: `Authorization: Bearer <ADMIN_JWT>`
  - Body: `{ "roleName": "GRANTOR" }`
  - Response (200): `{ "message": "Role assigned successfully", "userId": ..., "email": ... }`

### 3. Grant Management
* **Create Grant (Grantor Only)**: `POST /api/grants`
  - Headers: `Authorization: Bearer <GRANTOR_JWT>`
  - Body: `{ "title": "Research Grant", "description": "Details...", "amount": 25000.00 }`
  - Response (201): Created grant object.
* **View All Grants (All Roles)**: `GET /api/grants`
  - Headers: `Authorization: Bearer <JWT>`
* **View Grant by ID (All Roles)**: `GET /api/grants/{id}`
  - Headers: `Authorization: Bearer <JWT>`
* **Update Grant (Grantor Owner Only)**: `PUT /api/grants/{id}`
  - Headers: `Authorization: Bearer <GRANTOR_JWT>`
  - Body: `{ "title": "Updated Grant", "description": "Updated details...", "amount": 30000.00 }`
* **Delete Grant (Grantor Owner or Admin Only)**: `DELETE /api/grants/{id}`
  - Headers: `Authorization: Bearer <JWT>`

### 4. Application Management
* **Submit Application (Grantee Only)**: `POST /api/grants/{grantId}/apply`
  - Headers: `Authorization: Bearer <GRANTEE_JWT>`
  - Body: `{ "proposal": "Detailed project proposal..." }`
  - Response (201): Created application object.
* **View Applications for Grant (Grantor Owner Only)**: `GET /api/grants/{grantId}/applications`
  - Headers: `Authorization: Bearer <GRANTOR_JWT>`
  - Response (200): List of applications.
* **View Application Details (Applicant Grantee or Grantor Owner Only)**: `GET /api/applications/{appId}`
  - Headers: `Authorization: Bearer <JWT>`
  - Response (200): Application details.

---

## Running Automated Tests & Coverage

To verify security restrictions and endpoint configurations without running Docker services, you can run tests locally (if Java 8 is installed) or within Docker.

### Run Tests locally:
```bash
./mvnw clean test
```
This generates the test reports and runs statement coverage analysis.

### Run Tests via Docker:
```bash
docker-compose run app mvn clean test
```

### Coverage Report Location
The test coverage report is generated by **Jacoco** and placed directly in the `/coverage` directory at the project root:
- HTML Report: `[project-root]/coverage/index.html`
- Statements coverage meets the mandatory **>= 70%** requirement.
