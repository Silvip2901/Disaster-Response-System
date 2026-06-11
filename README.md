# DRS-Enhanced - Disaster Response System

A 3-tier distributed application built for COIT20258 Assignment 3.

- **Client**: JavaFX (Scene Builder FXML) GUI - `drs.Main`
- **Middle layer**: Multi-threaded socket server with the business logic - `drs.server.DRSServer`
- **Backend**: MySQL 8.0 database, created and seeded programmatically - `drs.server.DatabaseManager`

## Requirements

- JDK 21 or later (developed with JDK 25)
- MySQL Server 8.0 running on `localhost:3306`
- The JavaFX SDK and all jar libraries are included in this folder

## Setup

1. Open `src/main/java/drs/server/DatabaseManager.java` and set the
   `DB_USER` and `DB_PASSWORD` constants to match your local MySQL
   installation. Defaults are `root` / `root`.
2. Make sure the MySQL service (MySQL80) is running.

The database `drs_enhanced`, all tables, and the seed data are created
automatically the first time the server starts. A manual SQL script is
also provided in `sql/drs_enhanced.sql`.

## Running (batch scripts)

Run these from this folder, in order:

1. `compile.bat` - compiles all sources into `out\`
2. `run-server.bat` - starts the multi-threaded server (keep it open)
3. `run-client.bat` - starts the JavaFX client (can be run more than
   once for multiple simultaneous clients)
4. `test.bat` - compiles and runs the JUnit 5 tests

## Running (NetBeans or other IDE)

1. Open the project folder and add the two jars in `lib\` plus the
   JavaFX SDK (`openjfx-25.0.3_windows-x64_bin-sdk\javafx-sdk-25.0.3\lib`)
   to the project libraries.
2. Run `drs.server.DRSServer` first (plain Java application).
3. Run `drs.Main` with the VM options:
   `--module-path <path-to-javafx-lib> --add-modules javafx.controls,javafx.fxml`

## Login accounts

| Role        | Username    | Password  |
|-------------|-------------|-----------|
| Admin       | admin       | admin123  |
| Dispatcher  | dispatcher  | disp123   |
| Coordinator | coordinator | coord123  |
| Assessor    | assessor    | assess123 |
| Public user | public      | pub123    |

## Features

- Report disasters (hurricane, fire, earthquake, flood, tornado,
  tsunami, other) with location and severity
- Automatic priority scoring and prioritised report list
- Department coordination with per-disaster recommendations
- Dashboard with statistics and charts
- Evacuation shelter management (new feature 1): register shelters,
  track capacity, occupancy and open/full/closed status
- Resource request and allocation (new feature 2): request relief
  resources against a report with an approve/deliver workflow
- Audit log of all actions, stored in the database

## Privacy and security

- Passwords are stored as salted SHA-256 hashes
- Reporter phone and email are AES encrypted in the database and
  decrypted by the server for authorised staff
- Every change is written to a timestamped audit log together with
  the acting username (non-repudiation)
- The server enforces role-based access rights: assessments need a
  staff role, coordination and shelters need a coordinator role, and
  only an administrator can clear the audit log
