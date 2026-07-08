# Daily Stock Price Analyzer

A full-stack **Stock Market Tick Data Analyzer** built with React, Spring Boot, and MySQL. Upload stock tick data via CSV or manual entry, get instant statistical analysis, and review historical uploads through an interactive dashboard.

## Features

- **JWT Authentication** — Login, signup, and stateless session management
- **Role-Based Access** — `ROLE_USER` (own data) and `ROLE_ADMIN` (all uploads)
- **CSV Upload** — Parse tick data with OpenCSV
- **Manual Entry** — Add ticks one at a time
- **Statistical Analysis**
  - Highest / lowest / average price
  - Largest consecutive price swing
  - High/low price index and time
  - Stale feed detection (all identical prices)
- **Persistence** — MySQL stores uploads, ticks, and analysis results
- **Dashboard** — Summary cards, price line chart, tick table
- **Upload History** — Review past analyses without re-uploading

## Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | React 18, Vite, Bootstrap 5, Chart.js |
| Backend | Spring Boot 3, Spring Security, JWT |
| Database | MySQL (H2 in-memory for quick dev) |
| CSV Parsing | OpenCSV |

## Project Structure

```
StockMarketAnalyzer/
├── backend/                 # Spring Boot REST API
│   └── src/main/java/com/stockanalyzer/
│       ├── config/          # Security, CORS, data init
│       ├── controller/      # Auth, Stock, Admin APIs
│       ├── dto/             # Request/response objects
│       ├── entity/          # JPA entities
│       ├── repository/      # Data access
│       ├── security/        # JWT filter & service
│       └── service/         # Business logic
├── frontend/                # React SPA
│   └── src/
│       ├── components/      # Navbar, charts, summary
│       ├── context/         # Auth context (JWT)
│       ├── pages/           # Login, Dashboard, Upload, etc.
│       └── services/        # Axios API client
└── sample-data/             # Example CSV files
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8+ (optional — use H2 profile for quick start)

## Quick Start (H2 — no MySQL required)

### 1. Backend

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

API runs at `http://localhost:8080`

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

App runs at `http://localhost:5173`

## MySQL Setup

1. Create database (or let Spring create it):

```sql
CREATE DATABASE stock_analyzer;
```

2. Update `backend/src/main/resources/application.properties`:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. Run backend:

```bash
cd backend
mvn spring-boot:run
```

## Default Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| User | analyst | analyst123 |

## API Endpoints

### Auth (public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Register new user |
| POST | `/api/auth/login` | Login, returns JWT |

### Stocks (authenticated)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/stocks/upload` | Upload CSV (multipart) |
| POST | `/api/stocks/manual` | Submit manual ticks |
| GET | `/api/stocks/history` | User's upload history |
| GET | `/api/stocks/analysis/{id}` | Get analysis detail |

### Admin (ROLE_ADMIN only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/history` | All users' uploads |
| GET | `/api/admin/analysis/{id}` | Any analysis detail |

## CSV Format

```csv
Time,Price
09:15,100
09:16,102
09:17,101
```

Header row is optional. Use `sample-data/stock-ticks.csv` to test.

## Resume One-Liner

> Developed a full-stack Stock Price Analyzer using React, Spring Boot, and MySQL that accepts stock tick data through CSV uploads or manual entry, performs real-time statistical analysis (high, low, average, largest price swing, and stale-feed detection), stores historical analyses, and presents results through an interactive dashboard with JWT-based authentication and role-based access control.

## License

MIT
