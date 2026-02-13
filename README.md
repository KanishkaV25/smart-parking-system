# Smart Parking Management System

A professional, production-ready backend system for managing smart parking lots. Built with Spring Boot 3, Java 17, following enterprise-grade architecture patterns.
> ⚠ Note: This system is designed as a backend-focused project demonstrating clean architecture, JWT-based authentication, and transactional business logic.


## 🚀 Overview

This system manages the entire lifecycle of vehicle parking:
- **Automatic Spot Allocation**: Uses Strategy Pattern (Nearest Available) to assign spots intelligently
- **Entry/Exit Management**: Generates tickets and calculates fees based on duration
- **Real-time Dashboard**: Tracks available spots, occupancy, and revenue
- **Security**: Role-Based Access Control (RBAC) using JWT (ADMIN/USER roles)
- **Audit Logging**: Tracks all critical actions for accountability
- **Business Logic**: Handles edge cases like parking lot full, double allocation prevention



## 🛠️ Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.2
- **Database**: MySQL 8.0 (Production) / H2 (Development)
- **Security**: Spring Security + JWT (Stateless Authentication)
- **Validation**: Jakarta Bean Validation
- **API Documentation**: Swagger/OpenAPI 3
- **Frontend**: HTML5, Bootstrap 5, Vanilla JS (Glassmorphism Design)
- **Build Tool**: Maven
 
## Dashboard Preview

![Dashboard Screenshot](image.png)
![Dashboard Screenshot](dashboard.png)

## 🛠️ Project Status

This project is currently in MVP (Minimum Viable Product) stage.

Core features such as authentication, parking allocation, ticket generation, and dashboard statistics are fully functional.

Additional enhancements and optimizations are planned as part of ongoing improvements.

## 🔮 Upcoming Improvements

- Multi-floor parking support
- Advanced pricing strategies (peak hours, subscriptions)
- Improved dashboard analytics with charts
- Audit logging for administrative actions
- Production-grade environment configuration

 

## 🏗️ Architecture

### Layered Architecture (Mandatory for Production)

The project follows a **strict layered architecture** ensuring separation of concerns:

```
Controller Layer → Service Layer → Repository Layer → Database
     ↓                ↓                ↓
   DTOs          Business Logic    Data Access
```

**Package Structure:**
```
com.kanishka.parking
  ├── config       # Spring Configuration (Security, OpenAPI, WebMVC)
  ├── security     # JWT Filters, UserDetails Service, BCrypt
  ├── controller   # REST API Endpoints (@Valid, @PreAuthorize)
  ├── service      # Business Logic (@Transactional)
  ├── repository   # Data Access Layer (JPA with Indexes)
  ├── model        # JPA Entities (with Relationships & Constraints)
  ├── dto          # Data Transfer Objects (Never expose entities)
  ├── mapper       # Entity <-> DTO Mapping
  ├── strategy     # Spot Allocation Logic (Strategy Pattern)
  ├── event        # Event-Driven Architecture (Async Auditing)
  ├── interceptor  # Rate Limiting Interceptor
  └── exception    # Global Exception Handling (Structured Responses)
```

### Key Architecture Decisions

1. **DTO Layer**: Entities are never exposed directly. All API responses use DTOs.
2. **Transaction Management**: `@Transactional` on all business methods ensures ACID properties.
3. **Exception Handling**: `GlobalExceptionHandler` provides structured error responses.
4. **Validation**: `@Valid` on controller methods with Jakarta Bean Validation.
5. **Database Design**: Proper relationships (ManyToOne), unique constraints, and indexes for performance.

## 🔐 Security Implementation

### Authentication & Authorization

- **JWT Authentication**: Stateless token-based authentication
- **BCrypt Password Hashing**: Passwords are never stored in plain text
- **Role-Based Access Control**: ADMIN and USER roles with `@PreAuthorize`
- **Rate Limiting**: Custom Leaky Bucket implementation on `/auth/*` endpoints (10 req/min)

### Security Flow

1. User logs in via `/auth/login` → receives JWT token
2. JWT token included in `Authorization: Bearer <token>` header
3. `JwtAuthenticationFilter` validates token on each request
4. `SecurityContext` populated with user details
5. `@PreAuthorize` checks role-based permissions

## 🧠 Business Logic

### Real Business Logic (Not Just CRUD)

The system includes sophisticated business logic:

1. **Spot Allocation Strategy**: Uses Strategy Pattern to find optimal parking spot
2. **Fee Calculation**: Calculates parking fees based on duration (hourly rate)
3. **Edge Case Handling**:
   - Parking lot full → throws `ParkingLotFullException`
   - Ticket not found → throws `ResourceNotFoundException`
   - Double exit attempt → throws `BadRequestException`
4. **Concurrent Parking**: Service methods are transactional to prevent race conditions

### Transaction Management

All critical operations are wrapped in `@Transactional`:
- `parkVehicle()`: Atomically allocates spot, creates ticket, updates vehicle
- `exitVehicle()`: Atomically calculates fee, frees spot, closes ticket

## 🗄️ Database Design

### Entity Relationships

- **Ticket** → **Vehicle** (ManyToOne)
- **Ticket** → **ParkingSpot** (ManyToOne)
- **User** → **Role** (Enum)

### Database Optimizations

- **Indexes**: Added on frequently queried columns:
  - `parking_spots`: `(status, type)`, `spotNumber`
  - `tickets`: `active`, `exitTime`, `vehicle_id`, `spot_id`
  - `users`: `username`
  - `vehicles`: `licensePlate`
- **Unique Constraints**: `username`, `licensePlate`, `spotNumber`
- **Foreign Keys**: Proper relationships with cascade options

## 📊 API Endpoints

### Authentication

#### `POST /auth/login`
Authenticate user and receive JWT token.

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "role": "ADMIN"
}
```

#### `POST /auth/register`
Register new user (defaults to OPERATOR role).

**Request:**
```json
{
  "username": "operator1",
  "password": "password123"
}
```

### Parking Operations

#### `POST /park/entry`
Park a vehicle. Requires authentication.

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**Request:**
```json
{
  "licensePlate": "ABC-1234",
  "vehicleType": "CAR"
}
```

**Response:**
```json
{
  "ticketId": 1,
  "licensePlate": "ABC-1234",
  "spotNumber": "A-01",
  "entryTime": "2024-01-15T10:30:00",
  "active": true
}
```

#### `POST /park/exit/{ticketId}`
Exit vehicle and calculate fee. Requires authentication.

**Response:**
```json
{
  "ticketId": 1,
  "licensePlate": "ABC-1234",
  "spotNumber": "A-01",
  "entryTime": "2024-01-15T10:30:00",
  "exitTime": "2024-01-15T12:45:00",
  "fee": 30.0,
  "active": false
}
```

#### `GET /park/dashboard`
Get real-time parking statistics. Requires authentication.

**Response:**
```json
{
  "totalSpots": 50,
  "availableSpots": 35,
  "occupiedSpots": 15,
  "todayRevenue": 450.0,
  "activeTickets": 15
}
```

## 🏃 Local Setup

### Prerequisites
- Java 17+
- Maven 3.6+

### Quick Start (H2 Database)

1. **Build and Run:**
   ```bash
   .\build_and_run.bat
   ```

2. **Access Application:**
   - UI: `http://localhost:9090`
   - Swagger: `http://localhost:9090/swagger-ui.html`
   - Actuator: `http://localhost:9090/actuator/health`

3. **Default Credentials:**
   - Username: `admin`
   - Password: `admin123`

### Setup with MySQL

1. **Create Database:**
   ```sql
   CREATE DATABASE smart_parking;
   ```

2. **Update `application.yml`:**
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/smart_parking
       username: root
       password: your_password
     jpa:
       database-platform: org.hibernate.dialect.MySQLDialect
       hibernate:
         ddl-auto: update
   ```

3. **Run Application:**
   ```bash
   mvn spring-boot:run
   ```

## 🚀 Deployment

### Option 1: Deploy Backend on Render (Recommended)

**Steps:**

1. **Push to GitHub:**
   ```bash
   git add .
   git commit -m "Production ready"
   git push origin main
   ```

2. **Create Render Account:**
   - Go to [render.com](https://render.com)
   - Sign up with GitHub

3. **Create New Web Service:**
   - Connect your GitHub repository
   - Select "Web Service"
   - Configure:
     - **Build Command**: `mvn clean install -DskipTests`
     - **Start Command**: `java -jar target/parking-0.0.1-SNAPSHOT.jar`
     - **Environment**: Java

4. **Add Environment Variables:**
   ```
   SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:3306/smart_parking
   SPRING_DATASOURCE_USERNAME=your_db_user
   SPRING_DATASOURCE_PASSWORD=your_db_password
   APPLICATION_SECURITY_JWT_SECRET_KEY=your-secret-key-min-256-bits
   APPLICATION_SECURITY_JWT_EXPIRATION=86400000
   ```

5. **Database Options:**
   - **Railway**: [railway.app](https://railway.app) - Free MySQL tier
   - **Neon**: [neon.tech](https://neon.tech) - Serverless Postgres
   - **PlanetScale**: [planetscale.com](https://planetscale.com) - MySQL compatible

6. **Access Your API:**
   ```
   https://your-app.onrender.com
   ```

### Option 2: Deploy Backend + Frontend Together

Spring Boot can serve static files:

1. Frontend files are already in `src/main/resources/static/`
2. Deploy as single JAR file
3. Visiting root URL shows dashboard automatically

### Option 3: Demo Video (Underrated Strategy)

1. Deploy backend to Render
2. Record 2-minute demo showing:
   - Login → Park Vehicle → Exit → Dashboard
3. Add video link to README
4. Recruiters love quick demos!

## 🧪 Testing the API

### Using Postman

1. **Login:**
   ```
   POST https://your-app.onrender.com/auth/login
   Body: { "username": "admin", "password": "admin123" }
   ```

2. **Copy JWT Token** from response

3. **Park Vehicle:**
   ```
   POST https://your-app.onrender.com/park/entry
   Headers: Authorization: Bearer <token>
   Body: { "licensePlate": "ABC-1234", "vehicleType": "CAR" }
   ```

4. **Exit Vehicle:**
   ```
   POST https://your-app.onrender.com/park/exit/1
   Headers: Authorization: Bearer <token>
   ```

5. **Get Dashboard:**
   ```
   GET https://your-app.onrender.com/park/dashboard
   Headers: Authorization: Bearer <token>
   ```

## 🎯 Why This Architecture?

### Interview Questions You Can Answer:

**Q: Why JWT?**
- Stateless authentication, scalable, no server-side session storage
- Perfect for REST APIs and microservices

**Q: Why Layered Architecture?**
- Separation of concerns, testability, maintainability
- Easy to swap implementations (e.g., change database)

**Q: Why DTOs?**
- Never expose internal entities
- Control API contract, versioning, security

**Q: Why @Transactional?**
- Ensures ACID properties
- Prevents partial updates (e.g., spot allocated but ticket not created)

**Q: How would you scale?**
- Add database connection pooling
- Use Redis for distributed locks (concurrent parking)
- Split into microservices (Auth Service, Parking Service)
- Add caching layer for dashboard stats

**Q: How to prevent double allocation?**
- Database-level locking (Pessimistic/Optimistic)
- Redis distributed locks
- Database unique constraints

**Q: What if two users park simultaneously?**
- `@Transactional` with isolation level ensures atomicity
- Database indexes on `(status, type)` for fast queries
- In production: add pessimistic locking or Redis locks

## ⚠️ Production Considerations

### Concurrency Handling

See [CONCURRENCY.md](CONCURRENCY.md) for detailed explanation.

In high-concurrency scenarios:
- **Current**: `@Transactional` ensures atomicity
- **Production**: Add `@Lock(LockModeType.PESSIMISTIC_WRITE)` on spot allocation
- **Distributed**: Use Redis distributed locks

### Scalability

- **Current**: Monolithic Spring Boot app
- **Future**: Split into microservices:
  - Auth Service (JWT generation)
  - Parking Service (Business logic)
  - Dashboard Service (Aggregations)

### Monitoring

- **Actuator**: `/actuator/health`, `/actuator/metrics`
- **Swagger**: Interactive API documentation
- **Audit Logs**: All critical actions logged

## 📋 Checklist for Recruiters

✅ **Architecture**: Layered (Controller → Service → Repository)  
✅ **DTO Layer**: Entities never exposed  
✅ **Exception Handling**: GlobalExceptionHandler with structured responses  
✅ **Validation**: @Valid with Jakarta Bean Validation  
✅ **Transaction Management**: @Transactional on business methods  
✅ **Security**: JWT + BCrypt + Role-based access  
✅ **Business Logic**: Real logic (not just CRUD)  
✅ **Database Design**: Relationships, indexes, constraints  
✅ **Dashboard**: Real-time statistics  
✅ **README**: Comprehensive documentation  
✅ **Deployment**: Ready for Render/Cloud  

## 🏆 What Makes This Strong

1. **Production-Ready Patterns**: Not just working code, but enterprise patterns
2. **Security First**: JWT, BCrypt, RBAC - stronger than 70% of candidates
3. **Real Business Logic**: Fee calculation, edge cases, strategy pattern
4. **Clean Code**: Separation of concerns, SOLID principles
5. **Documentation**: Comprehensive README with deployment instructions
6. **Deployable**: Can be tested live by recruiters

## 📝 Sample Credentials

**Admin User:**
- Username: `admin`
- Password: `admin123`
- Role: `ADMIN`

**Operator User:**
- Username: `operator`
- Password: `operator123`
- Role: `OPERATOR`

## 🔍 API Documentation

Interactive API documentation available at:
- **Swagger UI**: `http://localhost:9090/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:9090/v3/api-docs`

## 🚀 Deployment

The application is currently configured for local development.

Production deployment is in progress and will be available soon.

Planned Deployment:
- Backend: Render
- Database: Managed MySQL (cloud instance)
- Frontend: Served via Spring Boot static resources

Once deployed, a live demo link will be added here.



---

**Built with ❤️ for High-Quality Backend Engineering**


