# Spring Boot Base Project

A clean Spring Boot base project template with user authentication and role management built-in.

## Features

- **User Management**: Complete user CRUD operations
- **Role-Based Access Control**: Built-in role management (USER, ADMIN, SUPER_ADMIN)
- **Firebase Authentication**: Integrated Firebase authentication
- **JWT Support**: JSON Web Token for API authentication
- **PostgreSQL**: Database with Flyway migrations
- **Swagger/OpenAPI**: API documentation out of the box
- **QueryDSL**: Type-safe JPA queries
- **MapStruct**: DTO mapping

## Project Structure

```
src/main/java/com/example/base/
├── annotation/       # Custom validation annotations
├── config/           # Configuration classes
├── constant/         # Constants and message constants
├── controller/       # REST controllers
├── dto/              # Data Transfer Objects
├── entity/           # JPA entities
├── enums/            # Enum types
├── exception/        # Custom exceptions and handlers
├── helper/           # Helper classes
├── projection/       # Database projections
├── repository/       # JPA repositories
├── response/         # API response DTOs
├── security/         # Security configuration
├── service/          # Business logic services
├── utils/            # Utility classes
└── validation/       # Custom validators
```

## Prerequisites

- Java 17+
- PostgreSQL
- Firebase project (for authentication)

## Quick Start

### 1. Clone the repository
```bash
git clone <repository-url>
cd base-project
```

### 2. Configure Database

Create a PostgreSQL database:
```sql
CREATE DATABASE base_db;
```

### 3. Set Environment Variables

Create a `.env` file or set environment variables:
```
DB_HOST=localhost
DB_PORT=5432
DB_NAME=base_db
DB_USER=postgres
DB_PASSWORD=password
DB_SCHEMA=public
```

### 4. Configure Firebase

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select existing one
3. Navigate to **Project Settings** > **Service Accounts**
4. Click **Generate New Private Key**
5. Save the file as `firebase-service-account.json` in `src/main/resources/`

### 5. Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Documentation

Access Swagger UI at: `http://localhost:8080/swagger-ui.html`

## Available Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | User login |
| POST | `/api/v1/auth/resend-verification` | Resend verification email |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users` | Get all users (paginated) |
| GET | `/api/v1/users/{id}` | Get user by ID |
| POST | `/api/v1/users/add-user` | Add new user |

### Roles
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/roles` | Get all roles |
| GET | `/api/v1/roles/{id}` | Get role by ID |
| POST | `/api/v1/roles` | Create new role |
| PUT | `/api/v1/roles/{id}` | Update role |
| DELETE | `/api/v1/roles/{id}` | Delete role |

### Current User
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/current-user` | Get current user info |
| PUT | `/api/v1/current-user` | Update current user |
| PUT | `/api/v1/current-user/avatar` | Update user avatar |

## Default Roles

The system comes with three default roles:
- `USER` - Standard user role
- `ADMIN` - Administrator role  
- `SUPER_ADMIN` - Super administrator role

## Configuration

### application.yml

Key configurations:
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASSWORD}

application:
  security:
    jwt:
      secret-key: ${JWT_SECRET_KEY}
      access-token-expiration: 86400000
      refresh-token-expiration: 604800000
```

## Building for Production

```bash
./gradlew build
```

The JAR file will be generated in `build/libs/`

## Running with Docker

```bash
# Build the image
docker build -t base-project .

# Run the container
docker run -p 8080:8080 base-project
```

## License

MIT License
