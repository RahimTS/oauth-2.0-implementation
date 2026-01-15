# OAuth 2.0 Implementation

A complete OAuth 2.0 Authorization Code Flow implementation using Spring Boot 4.0.1 and Java 17. This project demonstrates a microservices architecture with three independent applications: Authorization Server, Resource Server, and Client Application.

## Architecture Overview

```
┌──────────────────┐     ┌──────────────────┐     ┌──────────────────┐
│                  │     │                  │     │                  │
│      Client      │────▶│  Authorization   │     │    Resource      │
│   (Port 8082)    │◀────│     Server       │     │     Server       │
│                  │     │   (Port 8080)    │     │   (Port 8081)    │
│                  │     │                  │     │                  │
└────────┬─────────┘     └──────────────────┘     └────────▲─────────┘
         │                                                  │
         │              Protected API Request               │
         └──────────────────────────────────────────────────┘
```

## Project Structure

```
oauth-2.0-implementation/
├── authserver/          # OAuth 2.0 Authorization Server
├── client/              # OAuth 2.0 Client Application
├── resourceserver/      # OAuth 2.0 Resource Server
└── README.md
```

## Technologies

- **Java 17**
- **Spring Boot 4.0.1**
- **Spring Security OAuth2 Authorization Server**
- **Spring Security OAuth2 Client**
- **Spring Security OAuth2 Resource Server**
- **H2 Database** (in-memory)
- **Maven**

## Components

### Authorization Server (Port 8080)

The Authorization Server handles user authentication and issues JWT access tokens.

**Features:**
- OAuth 2.0 Authorization Code Grant Flow
- JWT token generation with RSA encryption (2048-bit keys)
- User consent management
- Refresh token support
- Scopes: `openid`, `profile`, `read`, `write`

**Test Users:**
| Username | Password | Roles |
|----------|----------|-------|
| rahim | password123 | USER |
| admin | admin123 | USER, ADMIN |

**Registered Client:**
- Client ID: `my-client`
- Client Secret: `secret`

### Client Application (Port 8082)

The Client Application initiates the OAuth flow and accesses protected resources.

**Endpoints:**
| Endpoint | Description |
|----------|-------------|
| `/` | Home page with login button |
| `/dashboard` | Protected - displays authenticated user info |
| `/call-api` | Makes authenticated request to Resource Server |

### Resource Server (Port 8081)

The Resource Server protects REST APIs and validates JWT tokens.

**Endpoints:**
| Endpoint | Access | Required Scope |
|----------|--------|----------------|
| `GET /api/public/hello` | Public | None |
| `GET /api/user/profile` | Protected | `read` |
| `GET /api/admin/dashboard` | Protected | `write` |

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/oauth-2.0-implementation.git
cd oauth-2.0-implementation
```

### 2. Start the Services

Start each service in a separate terminal:

**Terminal 1 - Authorization Server:**
```bash
cd authserver
./mvnw spring-boot:run
```

**Terminal 2 - Resource Server:**
```bash
cd resourceserver
./mvnw spring-boot:run
```

**Terminal 3 - Client Application:**
```bash
cd client
./mvnw spring-boot:run
```

> **Windows users:** Use `mvnw.cmd` instead of `./mvnw`

### 3. Test the OAuth Flow

1. Open your browser and navigate to `http://localhost:8082`
2. Click **"Login with My Auth Server"**
3. Enter credentials: `rahim` / `password123`
4. Accept the consent screen
5. You'll be redirected to the dashboard with your user information
6. Click **"Call API"** to make an authenticated request to the Resource Server

## OAuth 2.0 Flow Diagram

```
┌────────┐                                          ┌─────────────┐
│        │──────── 1. Login Request ───────────────▶│             │
│        │                                          │             │
│        │◀─────── 2. Redirect to Auth Server ──────│             │
│        │                                          │             │
│  User  │──────── 3. Login & Consent ─────────────▶│   Client    │
│        │                                          │ (Port 8082) │
│        │◀─────── 4. Authorization Code ───────────│             │
│        │                                          │             │
│        │                                          │             │
└────────┘                                          └──────┬──────┘
                                                           │
                    ┌──────────────────────────────────────┘
                    │
                    ▼
           ┌───────────────┐                    ┌──────────────┐
           │               │                    │              │
           │ Authorization │◀── 5. Exchange ────│    Client    │
           │    Server     │    Auth Code       │              │
           │ (Port 8080)   │                    │              │
           │               │─── 6. Return ─────▶│              │
           │               │    JWT Token       │              │
           └───────────────┘                    └──────┬───────┘
                                                       │
                                                       │ 7. API Request
                                                       │    with JWT
                                                       ▼
                                               ┌──────────────┐
                                               │   Resource   │
                                               │    Server    │
                                               │ (Port 8081)  │
                                               └──────────────┘
```

## Configuration

### Authorization Server (`authserver/src/main/resources/application.yaml`)

```yaml
server:
  port: 8080

spring:
  security:
    oauth2:
      authorizationserver:
        issuer: http://localhost:8080
```

### Client (`client/src/main/resources/application.yaml`)

```yaml
server:
  port: 8082

spring:
  security:
    oauth2:
      client:
        registration:
          my-auth-server:
            client-id: my-client
            client-secret: secret
            scope: openid,profile,read,write
```

### Resource Server (`resourceserver/src/main/resources/application.yaml`)

```yaml
server:
  port: 8081

spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080
```

## Debugging

### H2 Console

Access the Authorization Server's H2 database console at:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: *(empty)*

### Logging

Debug-level logging is enabled for Spring Security and OAuth2. Check the console output for detailed request/response information.

## Key OAuth 2.0 Endpoints

| Endpoint | URL |
|----------|-----|
| Authorization | `http://localhost:8080/oauth2/authorize` |
| Token | `http://localhost:8080/oauth2/token` |
| JWK Set | `http://localhost:8080/oauth2/jwks` |
| User Info | `http://localhost:8080/userinfo` |

## License

This project is for educational purposes.
