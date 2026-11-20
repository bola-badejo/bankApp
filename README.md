# Mini Bank — JavaFX + JDBC

Small banking system for teaching: register, login, deposit, withdraw, transfer.
Uses SQLite via JDBC (no DB server to install).

## Stack
- Java 17
- JavaFX 21
- SQLite (sqlite-jdbc)
- Maven

## Project layout
```
src/main/java/com/bank
├── Main.java              # entry point
├── db/Database.java       # JDBC connection + schema init
├── model/Account.java     # POJO
├── dao/AccountDAO.java    # all SQL lives here
└── ui/
    ├── LoginView.java
    ├── RegisterView.java
    └── DashboardView.java
```

A `bank.db` SQLite file is created next to the project on first run.

## Run

```bash
mvn clean javafx:run
```

## Run in IntelliJ
1. Open the project (pick the `pom.xml`).
2. Let Maven import.
3. Run `com.bank.Main`.
   If JavaFX complains about modules, add VM options:
   `--module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml`

## What to teach from this
- `Database.java` — opening a JDBC connection, creating tables.
- `AccountDAO.java` — `PreparedStatement`, `ResultSet`, parameterized queries (no SQL injection).
- `withdraw` / `transfer` — using transactions (`setAutoCommit(false)`, `commit`, `rollback`).
- `ui/*` — separation of UI from data access.

## Extensions for students
- Add a transactions table + statement view.
- Hash passwords (BCrypt).
- Add validation + better error dialogs.
- Replace SQLite with MySQL/Postgres by changing `Database.URL`.
