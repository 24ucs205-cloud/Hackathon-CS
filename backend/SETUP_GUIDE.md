# Setup Guide — Smart Hackathon Backend (PostgreSQL / Neon)

## 1. Prerequisites

- Java 17+
- Maven (bundled via `mvnw.cmd`)
- PostgreSQL database (local PostgreSQL or Neon serverless Postgres)
- Node.js for the frontend

## 2. Database

### Local PostgreSQL

Create a database:

```sql
CREATE DATABASE smart_hackathon;
```

And use a URL like:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/smart_hackathon"
$env:DATABASE_USERNAME = "postgres"
$env:DATABASE_PASSWORD = "your-password"
```

### Neon Postgres (recommended for hosting)

1. Create a project/branch in Neon.
2. Copy the pooled connection details.
3. Set the JDBC URL (replace the standard `postgresql://` URL with `jdbc:postgresql://`) and add `sslmode=require`:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://ep-xxx-pooler.<region>.aws.neon.tech/neondb?sslmode=require"
$env:DATABASE_USERNAME = "your-neon-user"
$env:DATABASE_PASSWORD = "your-neon-password"
```

The backend uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created/updated automatically on startup.

## 3. Environment variables

```powershell
cd D:\hackathon-backend
$env:JWT_SECRET = "replace-with-a-long-random-string-at-least-32-characters"
$env:DATABASE_URL = "jdbc:postgresql://..."
$env:DATABASE_USERNAME = "..."
$env:DATABASE_PASSWORD = "..."
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
$env:GEMINI_API_KEY = "your-key-here"   # optional
```

Never commit real credentials or the Gemini API key.

## 4. Run the backend

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

Watch for `Started HackathonBackendApplication`. `DataSeeder` creates/updates the demo Admin/Judge accounts.

## 5. Run the frontend

```powershell
cd D:\smart-hackathon-frontend
npm install
npm run dev
```

The frontend talks to `http://localhost:8080` by default, or to `VITE_API_URL` when set.

## 6. Demo credentials

| Role | Email | Password |
|---|---|---|
| ADMIN | admin@hackathon.com | Admin@123 |
| JUDGE | judge@hackathon.com | Judge@123 |

Change or remove these before a real deployment.

## 7. Hosting notes

- Netlify: frontend only (`frontend/`, Vite build).
- Render: backend Web Service (`backend/`, Docker) with `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS` set.
- Code execution is demo-only; use isolated execution before public/untrusted use.
