# focus.log

A personal time-tracking and task-management web app built for university students. Track study sessions by subject and course, manage assignments with due dates and weights, run Pomodoro timers, and view your study stats over time.

## Features

- **Subjects & courses** — plain subjects or full course entries with course code, instructor, credits, and quarter
- **Task management** — due dates, priority levels, assignment weights for courses, inline notes, completion tracking
- **Stopwatch & Pomodoro timer** — manual stopwatch per task, or Pomodoro with configurable work/break/long-break cycles
- **File attachments** — upload notes, homework, exams, or readings per subject; attach files to completed tasks
- **Stats & insights** — time by subject (today / this week / all-time), weekly activity strip, streaks, daily and weekly goal bars
- **Calendar view** — tasks plotted by due date across a monthly calendar
- **Multi-user with JWT auth** — register and log in; each user's data is fully isolated
- **Multiple themes** — dark, light, and several colour themes (indigo, forest, rose, sunset, ocean, mono, grape)

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | Vanilla HTML/CSS/JavaScript (single-file SPA, no framework) |
| Backend | Java 21, Spring Boot 4 |
| Database | PostgreSQL |
| Auth | Spring Security + JWT (jjwt) |
| Build | Maven |

## Running locally

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker (for the local Postgres instance)

### 1. Start the database

```bash
docker run --name focuslog-db \
  -e POSTGRES_PASSWORD=yourpassword \
  -e POSTGRES_DB=focuslog \
  -p 5432:5432 \
  -d postgres
```

To restart it after your machine reboots:
```bash
docker start focuslog-db
```

### 2. Configure the app

```bash
cp backend/src/main/resources/application.properties.example \
   backend/src/main/resources/application.properties
```

Edit `application.properties` and set:
- `spring.datasource.password` — the password you used above (`yourpassword`)
- `app.jwt.secret` — any random string of at least 32 characters (`openssl rand -hex 32`)

### 3. Run the backend

```bash
cd backend
mvn spring-boot:run
```

### 4. Open the app

Navigate to `http://localhost:8080`, register an account, and start tracking.

## Deployment

Package as a single executable jar that includes the frontend:

```bash
cd backend
mvn clean package -DskipTests
```

Run on any server with Java 21:

```bash
java -jar target/focuslog-backend-*.jar \
  --spring.datasource.url=jdbc:postgresql://your-host:5432/focuslog \
  --spring.datasource.username=focusloguser \
  --spring.datasource.password=your-prod-password \
  --app.jwt.secret=your-strong-random-secret-min-32-chars \
  --app.uploads-dir=/var/focuslog/uploads
```

Pair with nginx as a reverse proxy and Let's Encrypt for HTTPS. Add the systemd service file below to keep the app running across reboots.

### systemd service example

```ini
[Unit]
Description=focus.log
After=network.target postgresql.service

[Service]
Type=simple
WorkingDirectory=/opt/focuslog
ExecStart=/usr/bin/java -jar /opt/focuslog/app.jar \
  --spring.datasource.password=yourpassword \
  --app.jwt.secret=your-secret \
  --app.uploads-dir=/opt/focuslog/uploads
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

## Project structure

```
backend/
├── pom.xml
├── src/main/java/.../
│   ├── controller/          REST controllers
│   │   ├── AuthController         Register, login, /me
│   │   ├── SubjectController      CRUD for subjects (scoped to current user)
│   │   ├── TaskController         CRUD for tasks (nested under subject)
│   │   ├── SessionController      Log and retrieve time sessions
│   │   ├── FileController         Upload, download, delete files
│   │   └── PomodoroSettingsController  Per-user timer settings
│   ├── model/               JPA entities
│   │   ├── User, Subject, Task, Session, FileMetadata, PomodoroSettings
│   ├── repository/          Spring Data JPA repositories
│   └── security/            JWT auth
│       ├── JwtUtil                Token generation and validation
│       ├── JwtAuthFilter          Per-request token extraction
│       ├── SecurityConfig         Filter chain and CORS configuration
│       └── UserDetailsServiceImpl Bridge between User entity and Spring Security
└── src/main/resources/
    ├── application.properties         Runtime config (uses env var defaults)
    ├── application.properties.example Setup guide for new contributors
    └── static/index.html              The entire frontend (single-file SPA)
```

## API overview

All endpoints except `/api/auth/**` require `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create account, returns JWT |
| POST | `/api/auth/login` | Log in, returns JWT |
| GET | `/api/auth/me` | Get current user info |
| GET/POST | `/api/subjects` | List or create subjects |
| PUT/DELETE | `/api/subjects/{id}` | Update or delete a subject |
| GET/POST | `/api/subjects/{id}/tasks` | List or create tasks |
| PUT/DELETE | `/api/subjects/{id}/tasks/{taskId}` | Update or delete a task |
| GET | `/api/sessions` | All sessions for current user (newest first) |
| POST | `/api/sessions/task/{taskId}` | Log a time session |
| DELETE | `/api/sessions/{id}` | Delete a session |
| POST | `/api/subjects/{id}/files` | Upload a file |
| GET | `/api/subjects/{id}/files` | List files for a subject |
| GET | `/api/files/{id}/download` | Download a file |
| PUT | `/api/files/{id}/task` | Attach or detach a file from a task |
| DELETE | `/api/files/{id}` | Delete a file |
| GET/PUT | `/api/pomodoro-settings` | Get or update Pomodoro timer settings |

## License

MIT
