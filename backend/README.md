# Daily Stock Price Analyzer - Backend

Spring Boot REST API for stock tick data analysis with JWT authentication, role-based access, and MySQL persistence using **plain JDBC** (no Lombok, no H2, no Hibernate).

## Tech Stack

| Layer | Technology |
|-------|------------|
| Framework | Spring Boot 3.2 |
| Database | MySQL 8 |
| Data Access | Spring JDBC (`JdbcTemplate`) |
| Security | Spring Security + JWT |
| CSV Parsing | OpenCSV |

## Project Structure

```
backend/src/main/java/com/stockanalyzer/
├── config/          # Security, CORS, default users
├── controller/      # REST endpoints
├── dao/             # JDBC data access (UserDao, StockUploadDao)
├── dto/             # Request/response objects (full getters/setters)
├── exception/       # Custom exceptions & handler
├── model/           # Plain Java model classes
├── security/        # JWT filter & service
└── service/         # Business logic
```

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8 running locally

## Database Setup

```sql
CREATE DATABASE stock_analyzer;
```

Update credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

Tables are created automatically from `schema.sql` on startup.

## Run Backend

```bash
cd backend
mvn spring-boot:run
```

API: `http://localhost:8080`

## Default Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| User | analyst | analyst123 |

## API Endpoints

### Auth (public)
- `POST /api/auth/signup` — Register
- `POST /api/auth/login` — Login, returns JWT

### Stocks (authenticated)
- `POST /api/stocks/upload` — Upload CSV (multipart)
- `POST /api/stocks/manual` — Manual tick entry
- `GET /api/stocks/history` — User upload history
- `GET /api/stocks/analysis/{id}` — Analysis detail

### Admin (ROLE_ADMIN)
- `GET /api/admin/history` — All uploads
- `GET /api/admin/analysis/{id}` — Any analysis

## CSV Format

```csv
Time,Price
09:15,100
09:16,102
09:17,101
```
