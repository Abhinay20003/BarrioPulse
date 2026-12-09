# BarrioPulse

BarrioPulse is a neighborhood wellness analytics platform developed with ChiEAC. It helps instructors manage wellness offerings and supports the discovery of wellness opportunities within local communities.

## Technology Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- PostgreSQL
- Flyway Database Migrations
- Maven

### Frontend
- React
- TypeScript
- Vite
- Axios
- React Router
- Recharts
- Lucide React

## Project Structure

```text
BarrioPulse/
├── api/          # Spring Boot backend
├── web/          # React frontend
├── analytics/    # Analytics-related components
├── docs/         # Project documentation
├── .env.example  # Environment variable template
└── README.md
```

## Prerequisites

- Java 21
- Node.js and npm
- Docker Desktop
- PostgreSQL (provided through Docker)

## Local Development

### 1. Configure environment variables

Create a `.env` file in the project root using `.env.example` as a template.

Add your local database credentials and a securely generated JWT secret.

### 2. Start PostgreSQL

Start Docker Desktop and run:

```bash
docker start barriopulse-postgres
```

### 3. Start the backend

From the project root:

```bash
set -a
source .env
set +a
cd api
./mvnw spring-boot:run
```

Backend URL: `http://localhost:8081`

Health check: `http://localhost:8081/actuator/health`

### 4. Start the frontend

Open another terminal:

```bash
cd /Users/abhinaykumarnalband/BarrioPulse/web
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

## Security

- Keep `.env` out of version control.
- Never commit database passwords, JWT secrets, or other credentials.
- Use `.env.example` only for placeholder configuration values.
- Authenticated API endpoints use JWT authentication.

## Project Status

Currently implemented:
- Instructor registration and login
- JWT-based authentication
- Protected instructor dashboard
- Wellness offering creation
- View and manage instructor offerings
- Edit existing offerings
- PostgreSQL persistence

Further development will expand community-facing discovery and registration capabilities.