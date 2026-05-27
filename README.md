# ⚡ AI-Powered Task Management Portal

A full-stack task management application built with Spring Boot, React, and Google Gemini AI.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.2, Java 17 |
| Frontend | React 18, Vite, Tailwind CSS |
| Database | PostgreSQL |
| Auth | JWT (JSON Web Tokens) |
| AI | Google Gemini API (with fallback) |
| Bonus | SHA-256 mock blockchain hash |
| Docs | Swagger / OpenAPI |

---

## Setup Instructions

### Prerequisites
- Java 17+
- Node.js 18+
- PostgreSQL 14+
- (Optional) Docker & Docker Compose

---

### Option 1 — Run with Docker Compose

```bash
# 1. Clone the repo
git clone <your-repo-url>
cd ai-task-portal

# 2. Add your Gemini API key
export GEMINI_API_KEY=your-key-here

# 3. Start everything
docker-compose up --build
```

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

---

### Option 2 — Run Manually

#### Backend

```bash
cd backend

# Create a PostgreSQL database named 'taskportal'
# Then set environment variables:
export DATABASE_URL=jdbc:postgresql://localhost:5432/taskportal
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=yourpassword
export GEMINI_API_KEY=your-gemini-key

# Run
mvn spring-boot:run
```

#### Frontend

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

---

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, get JWT |

### Tasks (all require Bearer token)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | List tasks (pagination, filter, search) |
| POST | `/api/tasks` | Create task manually |
| POST | `/api/tasks/ai-create` | Create task with AI auto-fill |
| POST | `/api/tasks/ai-suggest` | Preview AI suggestion |
| GET | `/api/tasks/{id}` | Get one task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/summary` | Dashboard counts |

Full interactive docs: `http://localhost:8080/swagger-ui.html`

---

## Architecture Overview

```
ai-task-portal/
├── backend/                  # Spring Boot app
│   └── src/main/java/com/taskportal/
│       ├── controller/       # REST controllers
│       ├── service/          # Business logic
│       ├── repository/       # JPA repositories
│       ├── entity/           # JPA entities (User, Task)
│       ├── dto/              # Request/Response DTOs
│       ├── security/         # JWT filter, UserPrincipal
│       ├── config/           # Security, OpenAPI config
│       └── exception/        # Global error handling
└── frontend/                 # React + Vite app
    └── src/
        ├── pages/            # LoginPage, RegisterPage, DashboardPage, TasksPage
        ├── components/       # Layout, reusable UI
        ├── services/         # Axios API calls
        └── store/            # Zustand auth state
```

---

## AI Integration

**Feature: AI Task Description Generator (Option A)**

When creating a task, click the **✨ AI** button after entering a title. The system calls the Google Gemini API with a structured prompt and returns:

- `description` — a clear 2-3 sentence task description
- `priority` — suggested priority (LOW / MEDIUM / HIGH / URGENT)
- `estimatedHours` — estimated effort in hours

**Graceful Fallback:** If the Gemini API is unavailable or the key is not set, a rule-based fallback analyzes keywords in the title (e.g., "urgent", "presentation", "meeting") and returns a smart suggestion automatically. The UI shows whether the result was AI-powered or fallback.

---

## Bonus: Mock Blockchain Audit Trail

Every task gets a SHA-256 hash generated from its content + timestamp (stored in `blockchain_hash` column). This hash updates on every modification, simulating an immutable audit trail. Displayed in the task list as `🔗 abc12345...`.

---

## Database Schema

```sql
users
  id BIGINT PK
  username VARCHAR(50) UNIQUE
  email VARCHAR UNIQUE
  password VARCHAR
  full_name VARCHAR
  role VARCHAR (USER/ADMIN)
  created_at TIMESTAMP

tasks
  id BIGINT PK
  title VARCHAR(200)
  description TEXT
  priority VARCHAR (LOW/MEDIUM/HIGH/URGENT)
  status VARCHAR (TODO/IN_PROGRESS/DONE)
  due_date DATE
  estimated_hours DOUBLE
  ai_generated BOOLEAN
  blockchain_hash VARCHAR(64)
  created_at TIMESTAMP
  updated_at TIMESTAMP
  user_id BIGINT FK → users.id
```

---

## Deployment

| Service | Platform |
|---------|----------|
| Frontend | Vercel / Netlify |
| Backend | Render / Railway |
| Database | Supabase / Neon / Render |

---

## Assumptions

1. Single user role (USER) is sufficient; ADMIN role is defined but not used in this scope.
2. AI API key is provided via environment variable — never hardcoded.
3. The blockchain feature is a mock implementation using SHA-256 hashing to demonstrate the concept without a live blockchain network.
4. Password reset is out of scope for this assignment.
