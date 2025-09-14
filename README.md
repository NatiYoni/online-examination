# Online Examination System

A simple client–server Java application for creating, publishing, taking, and grading exams. The backend uses MySQL via JDBC; the frontend is a Swing UI. This project is organized into two Java packages: `server` (backend socket + DB) and `client` (Swing UI).

## Features
- Teacher
  - Create/update/delete exams and questions
  - Manage subjects
  - Publish/unpublish exams
  - See student results per exam
- Student
  - View published exams
  - Take exams with MCQ answers (A/B/C/D)
  - See personal results
- Admin/Shared
  - Unified schema: users, subjects, exams, questions, answers, results

## Project Structure
```
OnlineExaminationSystem/
  client/                # Swing UI (package `client`)
    ClientMain.java
    LoginUI.java
    RegisterUI.java
    TeacherUI.java
    StudentUI.java
    ...
  server/                # Server + DB bootstrap (package `server`)
    ServerMain.java
    ClientHandler.java
    DatabaseManager.java
  config/
    application.properties.example  # Copy to application.properties for local config
  resources/
    exam_log.txt                    # Client logs
    mysql-connector-j-9.3.0.jar     # (optional) JDBC connector here if needed
```

## Requirements
- Java 17+ (tested with Java 22)
- MySQL 8.x server running locally (default port 3306)
- MySQL JDBC driver (Connector/J)
  - VS Code settings reference: `AdvancedProgrammingProject/SecureExamSystem/lib/mysql-connector-j-9.3.0.jar`
  - You may also place the driver jar under `OnlineExaminationSystem/resources/` or `OnlineExaminationSystem/lib/`

## Database Setup
The server creates the database/tables automatically on first start.
- Default DB: `online_exam_system`
- If the DB does not exist, it is created with utf8mb4
- Tables created (if missing): `users`, `subjects`, `exams`, `questions`, `answers`, `results`
- Column `exams.published` is ensured to exist

Manual SQL (optional):
```sql
CREATE DATABASE IF NOT EXISTS online_exam_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_exam_system;
```

## Configuration
You can configure DB connection via environment variables or a local properties file.

- Environment variables (highest priority):
  - `DB_URL` (default: `jdbc:mysql://localhost:3306/online_exam_system?serverTimezone=UTC`)
  - `DB_USER` (default: `root`)
  - `DB_PASS` (default: empty)

- Local properties file (if env vars not set):
  - Copy the example file and fill in values:
    ```powershell
    Copy-Item -Path "OnlineExaminationSystem\config\application.properties.example" `
      -Destination "OnlineExaminationSystem\config\application.properties" -Force
    notepad "OnlineExaminationSystem\config\application.properties"
    ```
  - Example content:
    ```properties
    DB_URL=jdbc:mysql://localhost:3306/online_exam_system?serverTimezone=UTC
    DB_USER=root
    DB_PASS=your_mysql_password
    ```

- Client host/port overrides (optional):
  - `OES_SERVER_HOST` (default: `localhost`)
  - `OES_SERVER_PORT` (default: `12345`)

## Running
### VS Code (recommended)
- This repo includes `.vscode/settings.json` with Java source paths set to `OnlineExaminationSystem`
- Run configurations (if you created them) should point to:
  - Server main class: `server.ServerMain`
  - Client main class: `client.ClientMain`

### Command Line (Windows PowerShell)
Compile:
```powershell
# Adjust the connector path if you prefer the one under OnlineExaminationSystem\resources
javac -cp ".;AdvancedProgrammingProject\SecureExamSystem\lib\mysql-connector-j-9.3.0.jar" `
  OnlineExaminationSystem\server\*.java OnlineExaminationSystem\client\*.java
```

Run server:
```powershell
java -cp ".;AdvancedProgrammingProject\SecureExamSystem\lib\mysql-connector-j-9.3.0.jar" server.ServerMain
```

Run client (in a separate terminal):
```powershell
java -cp ".;AdvancedProgrammingProject\SecureExamSystem\lib\mysql-connector-j-9.3.0.jar" client.ClientMain
```

If you put the Connector/J jar under `OnlineExaminationSystem\resources`:
```powershell
$CP=".;OnlineExaminationSystem\resources\mysql-connector-j-9.3.0.jar"
javac -cp $CP OnlineExaminationSystem\server\*.java OnlineExaminationSystem\client\*.java
java  -cp $CP server.ServerMain
java  -cp $CP client.ClientMain
```

## Usage Flow
- Start `server.ServerMain` — it opens port `12345` and prepares the DB
- Start `client.ClientMain` — login/register screen appears
- Teacher creates subjects → exams → questions; publishes exams
- Students see published exams, take them, and view results

## Troubleshooting
- Access denied (using password: NO)
  - Set `DB_PASS` via env vars or `config/application.properties`
- Unknown database `online_exam_system`
  - Start server once (auto-creates) or run the manual SQL above
- Unknown column `e.published`
  - The server ensures this column; if a legacy table persists, run:
    ```sql
    ALTER TABLE exams ADD COLUMN IF NOT EXISTS published BOOLEAN NOT NULL DEFAULT FALSE;
    ```
- No suitable driver found
  - Ensure the MySQL Connector/J jar is on the classpath (see compile/run commands) or configured in VS Code referenced libraries
- Client freezes on login
  - Login is performed on a background thread; if you reverted it, restore the latest version of `LoginUI.java`

## Security Notes
- Passwords are currently stored in plaintext for demo simplicity. For production, switch to a secure hash (e.g., BCrypt) and update login/register accordingly.
- Never commit real DB credentials; keep them in env vars or a local `application.properties` which is git-ignored.

## Next Steps
- Add password hashing (BCrypt)
- Pagination/filtering for exam lists
- Better role-based screens
- Packaging with Maven/Gradle for simpler dependency management

## Developers
- Natnael Yonas
- Nikodimos Hunegn
- Mesud Melaku
