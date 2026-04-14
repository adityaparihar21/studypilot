# AI Smart Study Planner

A Java desktop application built with JavaFX and MySQL. It combines object-oriented design, database-backed storage, and a premium iOS-style UI.

## Features

- Login/Register with MySQL authentication
- Subject and task management
- Smart schedule generation based on priority and deadlines
- Progress tracking and animated dashboards
- Rule-based AI study suggestions
- Reminder system stored in the database
- iOS-inspired design with soft pastel cards
- Dark mode toggle

## Project Structure

- `src/main/java/com/aismartstudyplanner`
  - `controller/` – JavaFX controllers
  - `database/` – JDBC connection layer
  - `model/` – OOP data models and enums
  - `service/` – business logic and scheduling engine
  - `utils/` – helper utilities and session context
- `src/main/resources/ui/fxml/` – FXML views
- `src/main/resources/ui/css/` – stylesheet
- `sql/schema.sql` – MySQL schema

## Setup Guide

### 1. Install Java

Install JDK 17 or later.

### 2. Install MySQL

Create a database and user for the planner.

### 3. Create the database schema

Run the SQL in `sql/schema.sql`:

```sql
source sql/schema.sql;
```

### 4. Configure database credentials

Open `src/main/java/com/aismartstudyplanner/database/DatabaseManager.java` and update:

- `URL`
- `USER`
- `PASSWORD`

You can also configure the database connection with environment variables:

```bash
export DB_URL="jdbc:mysql://localhost:3306/ai_study_planner?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER="root"
export DB_PASSWORD="newpassword123"
```

If MySQL is installed with Homebrew, make sure the service is running:

```bash
brew services start mysql
```

### 5. Build and run

From the project root:

```bash
mvn clean javafx:run
```

### 6. Login credentials

Register a new account from the login screen.

## Notes

- Passwords are hashed with SHA-256 before storage.
- The application uses `PreparedStatement` for database queries.
- Schedule generation is smartly ordered by deadline and priority.

## Optional Enhancements

- Add Pomodoro timer audio cues
- Add drag-and-drop task reordering
- Connect AI suggestions to natural language models
