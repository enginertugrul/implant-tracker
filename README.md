# İmplant Takibi — Implant Tracker

> A cross-platform desktop application for managing dental implant patients and follow-up appointments.
> Built with JavaFX 21 using a layered architecture, Hibernate ORM, Flyway migrations, and a custom lightweight dependency injection.

[![CI](https://github.com/enginertugrul/implant-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/enginertugrul/implant-tracker/actions/workflows/ci.yml)

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21.0.9-blue?logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-red?logo=apachemaven&logoColor=white)
![Hibernate](https://img.shields.io/badge/ORM-Hibernate%206-59666C?logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/Database-MySQL-4479A1?logo=mysql&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green)

---

## Table of Contents

- [About the Project](#about-the-project)
- [Download](#download)
- [Project Goals](#project-goals)
- [Project History](#project-history)
- [Screenshots](#screenshots)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture Overview](#architecture-overview)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Running in Development](#running-in-development)
- [Running Tests](#running-tests)
- [Building Native Installers](#building-native-installers)
- [Configuration](#configuration)
- [Documentation](#documentation)
- [License](#license)

---

## About the Project

**Implant Tracker** is a desktop GUI application designed for clinics to manage implant patients and track follow-up appointments.

The application includes patient management, appointment scheduling, calendar-based tracking, multi-admin support, database backup utilities, and system tray integration within a fully installable native desktop application.

> **Note:** The UI language is currently Turkish because the application was originally designed for the Turkish healthcare market.

For a detailed account of each architectural decision and its rationale, see [`DECISIONS.md`](docs/DECISIONS.md).

---

## Download

Get the installer from the [latest release](https://github.com/enginertugrul/implant-tracker/releases/latest):

- Windows 10/11 (x64): `.msi`
- Debian / Ubuntu (x64): `.deb`

> **The installers are not code-signed.** When you open the `.msi`, Windows SmartScreen may show "Windows protected your PC". Select **More info**, then **Run anyway**. The prompt for administrator rights then shows "Unknown publisher"; select **Yes** to install.

The installer includes Java, so you do not need to install it. You need:

- **A MySQL 8 server with an empty database.** It can run on the same computer or on another one. See [Create the database](#2-create-the-database).
- **A `config.properties` file with the database settings.** Start the app once: it creates the file, shows where it is, and closes. Fill in `db.url`, `db.user` and `db.password`, then start the app again. The file is in `%ProgramData%\ImplantTracker\` on Windows and in `~/.config/implant-tracker/` on Linux; see [Configuration](#configuration).

On the next start, Flyway creates the tables, and the app opens the admin panel so you can create the first admin account.

> **Backups** need `mysqldump` on the computer that runs the app. It comes with MySQL Server and the MySQL client tools. The app looks for it on `PATH` and, on Windows, also under `%ProgramFiles%\MySQL`.

---

## Project Goals

This project was primarily developed as a learning-oriented portfolio application focused on applying software engineering practices commonly used in larger production systems.

The main goals of the project were:

* applying clean code principles
* designing a layered architecture
* practicing rich domain-oriented design
* understanding Hibernate and JPA internals
* managing transactions explicitly
* implementing lightweight dependency injection
* separating DTOs from entities
* building testable service and repository layers
* working with asynchronous JavaFX operations
* exploring logging, migrations, packaging, and deployment concerns

Although the application itself solves a real business problem, some architectural decisions intentionally explore patterns and infrastructure that would typically appear in larger enterprise applications.

The project should therefore be viewed both as:

* a functional desktop application
* and a technical learning showcase


---

## Project History

The app was built for a dental clinic, starting in January 2025. The clinic needed it urgently, so the first version was delivered in May 2025, and the Git history starts with that delivery. These versions were installed at the clinic:

| Tag       | Date       | Main changes for the clinic                                       |
|-----------|------------|-------------------------------------------------------------------|
| `v0.1.0`  | 2025-05-02 | First delivery                                                    |
| `v0.2.0`  | 2025-05-30 | Add and update appointments from the done page; resizable layouts |
| `v0.3.0`  | 2025-07-03 | Admin panel                                                       |
| `v0.4.0`  | 2025-09-19 | New database design (see below)                                   |
| `v0.4.1`  | 2025-09-25 | Tables load page by page                                          |
| `v0.4.3`  | 2025-10-12 | Lower memory use                                                  |
| `v0.5.0`  | 2025-10-28 | Loading screen at start, smoother page changes                    |
| `v0.6.0`  | 2025-12-03 | Warning for appointments on Sundays and national holidays         |
| `v0.9.0`  | 2025-12-23 | Log export, database backup, hide to system tray                  |
| `v0.10.1` | 2026-01-26 | Installers and Java 21, rounded panes, input feedback             |
| `v0.11.0` | 2026-04-08 | Redesign of all pages; the clinic runs this version today         |

The tags in between were not installed at the clinic. All version numbers were assigned in December 2026, following `Semantic Versioning` . `pom.xml` in those commits still shows the version of that time.

**No migration script for `v0.4.0`.** This version replaced the tables completely. The clinic had only 15–20 appointments at that point, so instead of a one-off migration, the receptionist preferred to enter them again in the new version. Since `v0.4.0`, Flyway handles every schema change as a versioned migration.

Version 1.0.0 is the first public release.

---

## Screenshots



### Login

![Login Screen](docs/screenshots/login-demo.gif)

> The login screen uses BCrypt-verified credentials and is the application entry point for all admin accounts.

---


### Appointment Tracking & Patient Management

![Appointment Tracking](docs/screenshots/home-and-alteration-demo.gif)

> The dashboard (Home Page) centralizes patient searches, appointment tracking, and actionable appointment alerts. This sequence demonstrates the tracking and alteration flow of appointments, featuring responsive UI components, real-time input validation, and immediate table updates upon successful database transaction commits.

---



### Appointment & Patient Creation

![Appointment & Patient Creation](docs/screenshots/insertion-demo.gif)

> The registration interface allows administrators to seamlessly search, add patients, and schedule appointments in a single flow.

---


### Admin Panel

![Admin Panel](docs/screenshots/admin-panel-demo.gif)

> The admin panel supports multi-admin management, one-click database backup via `mysqldump`, and log archiving for bug reporting with guides.

---

## Features

* Patient registration and management
* Appointment scheduling and follow-up tracking
* Interactive month-grid calendar view
* Upcoming appointment reminders
* Alarmed / overdue appointment tracking
* Multi-admin management system
* BCrypt-based authentication
* Database backup utilities
* Log archiving for bug reporting
* System tray integration
* Custom alert/dialog framework
* Real-time input validation
* Asynchronous database operations
* Native installer generation for Windows and Linux

---

## Tech Stack

| Category           | Technology                       |
|--------------------|----------------------------------|
| Language           | Java 21                          |
| UI Framework       | JavaFX 21                        |
| UI Components      | MaterialFX                       |
| ORM                | Hibernate ORM 6                  |
| Database           | MySQL                            |
| Connection Pool    | HikariCP                         |
| Database Migration | Flyway                           |
| Logging            | SLF4J + Logback                  |
| Build Tool         | Maven                            |
| Packaging          | Maven Shade Plugin               |
| Native Packaging   | jpackage + jpackage-maven-plugin |
| Security           | jBCrypt                          |
| Testing            | JUnit 5                          |
| Mocking            | Mockito                          |
| Assertions         | AssertJ                          |
| Test Database      | H2                               |
| Asset Versioning   | Git LFS                          |

---

## Architecture Overview

The application follows a classic four-layer architecture — UI, Service, Repository, and Infrastructure — with all cross-layer dependencies resolved through a custom lightweight dependency injection system.

```mermaid
flowchart TD
    A["<b>JavaFX UI Layer</b><br/>Controllers · Alert System · Input Validation"]
    B["<b>Service Layer</b><br/>IAdminService · IPatientService · IAppointmentService<br/>Business Logic · Validation · Error Mapping"]
    C["<b>Repository Layer</b><br/>IAdminRepository · IPatientRepository · IAppointmentRepository<br/>JPA / Hibernate · Criteria API · EntityManager"]
    D["<b>Infrastructure Layer</b><br/>DatabaseConfig · HikariCP · JPAUtil · Flyway · MySQL"]

    A -->|"@InjectService (custom DI)"| B
    B -->|"TransactionRunner"| C
    C --> D
```

### Domain Model

The three core JPA entities — `Admin`, `Patient`, and `Appointment` — are modelled as rich domain objects rather than anemic data holders. Business constraints and invariants (e.g., appointment ownership, patient identity by citizen number) are enforced within the entities and the service layer, not scattered across controllers.

### Key Architectural Decisions

**Custom DI container** — A `ServiceLocator` + `@InjectService` annotation + `DependencyInjector` replaces a full IoC framework. Concrete implementations are wired once in `DependencyConfig` at startup and injected into controllers via annotation based (`@InjectService`) reflection, keeping the application self-contained with no external container overhead.

**TransactionRunner** — A shared abstraction wraps the `EntityManager` lifecycle and handles transaction commit and rollback, keeping all transaction management out of service classes and repositories.

**DTO-based service boundaries** — Every service method accepts or returns a DTO (e.g., `PatientViewDTO`, `AdminFormDTO`). JPA entities never cross into the controller layer, enforcing a clean separation between persistence state and UI state.

**Async with virtual threads** — `CompletableFuture.supplyAsync(..., BackgroundExecutor.get())` loads the dashboard data on a Java 21 virtual thread executor. Results are marshalled back to the JavaFX Application Thread with `Platform.runLater()`.

**Flyway schema versioning** — All schema changes are tracked as versioned SQL migration scripts under `db/migration/`. Flyway applies them automatically on startup, making it safe to evolve the schema across installations without manual intervention.

For the full package-by-package breakdown, see [`ARCHITECTURE.md`](docs/ARCHITECTURE.md).
For engineering tradeoffs and rationale behind each decision, see [`DECISIONS.md`](docs/DECISIONS.md).

---

## Project Structure

```text
implant-tracker/
├── src/
│   ├── main/
│   │   ├── java/com/enginertugrul/implant_tracker/
│   │   │   ├── config/          # AppConfig, DatabaseConfig, DependencyConfig, CustomPersistenceUnitInfo
│   │   │   ├── controller/      # BaseController, alert controllers, interactive controllers
│   │   │   │   ├── alert/       # AlertController, Error/Warning/Confirmation/Auth dialogs
│   │   │   │   └── interactive/ # HomeController, AdminPanelController, LoginController, ...
│   │   │   ├── di/              # @InjectService, DependencyInjector, ServiceLocator
│   │   │   ├── enums/           # ViewFile (FXML path registry)
│   │   │   ├── exception/       # ServiceException, ConfigurationException, AuthenticationException, ...
│   │   │   ├── model/
│   │   │   │   ├── dto/         # AdminFormDTO, AdminViewDTO, PatientViewDTO, AppointmentViewDTO, ...
│   │   │   │   └── entity/      # Admin, Patient, Appointment  (JPA @Entity classes)
│   │   │   ├── repository/      # IAdminRepository, IPatientRepository, IAppointmentRepository + impls
│   │   │   ├── security/        # PasswordHasher interface, JBCryptPasswordHasher
│   │   │   ├── service/         # IAdminService, IPatientService, IAppointmentService + impls
│   │   │   ├── transaction/     # TransactionRunner
│   │   │   ├── ui/              # Alert factory, InputValidator, SystemTrayIntegration, util
│   │   │   ├── util/            # BackgroundExecutor, DatabaseBackupUtil, DateUtil, FontUtil, JPAUtil
│   │   │   ├── ImplantTrackerApp.java   # JavaFX Application entry point
│   │   │   └── Launcher.java            # Plain main() to work around JavaFX module restrictions
│   │   └── resources/
│   │       ├── com/enginertugrul/implant_tracker/
│   │       │   ├── fonts/       # Ubuntu font files
│   │       │   ├── images/      # App icons and images (.ico, .png, .jpg); PNG and JPG files use Git LFS
│   │       │   ├── styles/      # Stylesheets: interactive/ (pages), alert/ (dialogs), common/
│   │       │   └── view/        # FXML files: interactive/ (pages), alert/ (dialogs)
│   │       ├── db/migration/    # Flyway SQL migration scripts (V1__, V2__, ...)
│   │       ├── sound/           # Alert sounds (.mp3)
│   │       ├── config.properties.example # Template for config.properties
│   │       ├── logback-dev.xml          # Development logging configuration (console)
│   │       └── logback.xml              # Production logging configuration
│   └── test/
│       ├── java/                # Unit tests (*Test.java) and integration tests (*IT.java)
│       └── resources/META-INF/persistence.xml   # Test persistence unit (H2 in-memory)
├── docs/
│   ├── screenshots/             # Screenshots and GIFs used in this README
│   ├── ARCHITECTURE.md
│   └── DECISIONS.md
├── licenses/                    # License texts of the bundled libraries and fonts
├── config.properties            # Local development settings (gitignored, you create it)
├── README.md
└── pom.xml
```

---

## Prerequisites

Before running or building the project, ensure the following are installed and available on your `PATH`:

| Requirement  | Minimum Version | Notes                                                                      |
|--------------|-----------------|----------------------------------------------------------------------------|
| JDK          | 21              | Must be a full JDK, not just a JRE. Temurin / OpenJDK recommended.         |
| MySQL Server | 8.0             | Running locally or accessible via network.                                 |
| Maven        | —               | Not needed: the Maven Wrapper (`./mvnw`) downloads Maven on the first run. |
| Git LFS      | 3.0             | Required to correctly pull binary assets (`.png`, `.jpg`) in `resources/`. |

Additional requirements for native packaging:

| Tool        | Minimum Version | Notes                                                      |
|-------------|-----------------|------------------------------------------------------------|
| WiX Toolset | 3.11            | **Windows only** — required by `jpackage` to build `.msi`. |
| `mysqldump` | —               | Required only for the in-app database backup feature.      |

> **Java 21 is the compile target.** The project will not compile on earlier JDK versions.

---

## Installation & Setup

### 1. Clone the repository

```bash
git clone https://github.com/enginertugrul/implant-tracker.git
cd implant-tracker
```

> **Git LFS required.** Binary assets under `src/main/resources/.../images/` (`.png`, `.jpg`) are tracked with [Git LFS](https://git-lfs.com) rather than stored directly in Git. If you don't have it installed:
> ```bash
> git lfs install
> git lfs pull
> ```
> Without this, those image files will be checked out as small text pointers instead of actual binaries.


### 2. Create the database

Connect to your MySQL server as an administrator (for example `root`), then create the database and a separate user for the app:

```sql
CREATE DATABASE implant_tracker;

CREATE USER 'implant_app'@'localhost' IDENTIFIED BY 'choose_a_strong_password';
GRANT ALL PRIVILEGES ON implant_tracker.* TO 'implant_app'@'localhost';
```

This user can connect only from the same computer and can reach only this database. It needs all privileges there, because Flyway creates and changes the tables. If MySQL runs on another computer, replace `localhost` with the address of the computer that runs the app.

> Flyway will apply all schema migrations automatically on first launch — you do not need to run any SQL scripts manually.


### 3. Configure the database connection

The app reads its database settings from a `config.properties` file. This file is never packaged into the JAR or the installer, so your credentials stay on your computer.

- **Running from source:** copy the template to the project root, where Git ignores it:

  ```bash
  cp src/main/resources/config.properties.example config.properties
  ```

- **Using an installer:** start the app once. It creates the file, shows you where it is, and closes.

Then fill in the user and the password from step 2:

```properties
db.url=jdbc:mysql://localhost:3306/implant_tracker
db.user=implant_app
db.password=choose_a_strong_password
```

For all settings and file locations, see [Configuration](#configuration).

### 4. Build the project

```bash
./mvnw clean package -DskipTests
```

> **On Windows,** run `.\mvnw.cmd` instead of `./mvnw`, here and in the commands below.

---

## Running in Development

Use the JavaFX Maven plugin to launch the application directly from source:

```bash
./mvnw javafx:run
```

This reads `config.properties` from the project root and uses the `logback-dev.xml` logging configuration, which outputs verbose logs to the console.

> On first run, Flyway will detect an empty database and apply all migrations from `src/main/resources/db/migration/` automatically.
> You will then be prompted to create the first admin account.

---

## Running Tests

The test suite is split into **unit tests** (mocked dependencies, no database) and **integration tests** (H2 in-memory database):

```bash
# Run unit tests only
./mvnw test


# Run unit tests and integration tests
./mvnw verify


# Skip all tests (not recommended)
./mvnw clean package -DskipTests
```

Test classes follow these naming conventions:

| Convention     | Type             | Example                       |
|----------------|------------------|-------------------------------|
| `*Test.java`   | Unit test        | `PatientServiceImplTest.java` |
| `*IT.java`     | Integration test | `PatientRepositoryIT.java`    |

Integration tests use an in-memory H2 database configured in `src/test/resources/META-INF/persistence.xml` with `hibernate.hbm2ddl.auto=create-drop`. No external database is required to run the test suite.

---

## Building Native Installers

The project uses `jpackage` via `jpackage-maven-plugin` to produce self-contained native installers with a bundled JRE image. The target format is determined by the active Maven profile.

### Windows (.msi)

```powershell
.\mvnw.cmd clean package -P msi
```

Output: `target/dist/Implant Takibi-1.0.0.msi`

> Requires the **WiX Toolset 3.11** to be installed and available on your `PATH`.

### Debian / Ubuntu (.deb)

```bash
./mvnw clean package -P deb
```

Output: `target/dist/implant-takibi_1.0.0_amd64.deb`

### Red Hat / Fedora (.rpm)

```bash
./mvnw clean package -P rpm
```

Output: `target/dist/implant-takibi-1.0.0.x86_64.rpm`

> The build first assembles a shaded (fat) JAR via `maven-shade-plugin`, copies it to `target/jpackage-input/` together with the license files, and then `jpackage` bundles it with a Java runtime into the final native installer. The runtime contains the JDK's default set of modules, not only the ones the app uses; see [`DECISIONS.md`](docs/DECISIONS.md#why-i-didnt-package-the-app-using-jlinks-custom-jre).

---

## Configuration

### `config.properties`

| Situation                        | File location                                                                                                                  |
|----------------------------------|--------------------------------------------------------------------------------------------------------------------------------|
| `-Dimplant.config=<path>` is set | The given path. `./mvnw javafx:run` uses this option to read the file in the project root.                                     |
| Windows                          | `%ProgramData%\ImplantTracker\config.properties`, shared by all Windows accounts on the computer                               |
| Linux                            | `~/.config/implant-tracker/config.properties`, or `$XDG_CONFIG_HOME/implant-tracker/config.properties` if that variable is set |

If the file is missing, the app creates it from a template, shows its location, and closes.

| Property      | Required | Description                                                          | Example                                       |
|---------------|----------|----------------------------------------------------------------------|-----------------------------------------------|
| `db.url`      | Yes      | JDBC connection URL, in the form `jdbc:mysql://host:port/database`   | `jdbc:mysql://localhost:3306/implant_tracker` |
| `db.user`     | Yes      | Database username                                                    | `implant_app`                                 |
| `db.password` | Yes      | Database password                                                    | `your_password`                               |
| `dev.email`   | No       | Support email, shown in error messages and in the admin panel guides | `support@example.com`                         |

- Restart the app after you change the file.
- If a value contains a backslash, write it twice: `pass\word` becomes `pass\\word`.
- Spaces after the password count as part of the password.
- Save the file as UTF-8.

### HikariCP Connection Pool

Configured in `DatabaseConfig.java`:

| Setting             | Value      | Description                               |
|---------------------|------------|-------------------------------------------|
| `maximumPoolSize`   | 10         | Maximum number of connections in the pool |
| `minimumIdle`       | 5          | Minimum idle connections maintained       |
| `idleTimeout`       | 300 000 ms | Time before idle connections are released |
| `connectionTimeout` | 10 000 ms  | Max wait time when acquiring a connection |

### Logging

| Environment | Config file       | Output                                                         |
|-------------|-------------------|----------------------------------------------------------------|
| Production  | `logback.xml`     | Rolling file appender (`${user.home}/implant-takibi/logs/`)    |
| Development | `logback-dev.xml` | Console with verbose output (activated by `./mvnw javafx:run`) |

In production, log files go to `${user.home}/implant-takibi/logs/`. To use another folder, set `LOG_DIR` as a system property or an environment variable. The admin panel provides a one-click button to zip and export logs to the desktop for bug reporting.

---

## Documentation

| File              | Purpose                                         |
|-------------------|-------------------------------------------------|
| `README.md`       | Project overview, setup, and usage              |
| `ARCHITECTURE.md` | Full package-by-package technical breakdown     |
| `DECISIONS.md`    | Engineering decisions, tradeoffs, and rationale |

---

## License

This project is licensed under the **MIT License**. See the [`LICENSE`](LICENSE) file for details.


### Third-Party Software
The application uses open-source libraries, which keep their own licenses. [`THIRD-PARTY.txt`](THIRD-PARTY.txt) lists them with their versions and licenses. The license texts and copyright notices are in [`licenses/`](licenses/). The installers contain both.

---

*Developed by [Engin Ertuğrul](https://github.com/enginertugrul)*