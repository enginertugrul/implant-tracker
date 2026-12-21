# Architecture — İmplant Takibi (Implant Tracker)

> Full technical reference for the package structure, layer responsibilities, design patterns,
> and component interactions of the Implant Tracker desktop application.
>
> For engineering tradeoffs and decision rationale, see [`DECISIONS.md`](DECISIONS.md).

---

## Table of Contents

- [Layered Architecture](#layered-architecture)
- [Application Startup Sequence](#application-startup-sequence)
- [Custom Dependency Injection](#custom-dependency-injection)
- [Transaction Management](#transaction-management)
- [Domain Model](#domain-model)
- [Data Transfer Objects (DTOs)](#data-transfer-objects-dtos)
- [Layer Details](#layer-details)
  - [Infrastructure Layer](#1--infrastructure-layer)
  - [Repository Layer](#2--repository-layer)
  - [Service Layer](#3--service-layer)
  - [UI Layer](#4--ui-layer)
    - [Controller Hierarchy](#controller-hierarchy)
    - [Alert System](#alert-system)
    - [Memory Leak Prevention](#memory-leak-prevention)
    - [UI Utilities And Helpers](#ui-utilities-and-helpers)
- [Error Handling Strategy](#error-handling-strategy)
  - [Caught Exceptions](#caught-exceptions)
  - [Uncaught Exceptions](#uncaught-exceptions)
- [Asynchronous Threading Model](#asynchronous-threading-model)
- [Security Design](#security-design)
- [Testing Strategy](#testing-strategy)
- [Build and Packaging Pipeline](#build-and-packaging-pipeline)

---



## Layered Architecture

The application is built around a four-layer architecture . Each layer depends only on the layer directly below it; no layer reaches upward. Cross-layer communication is mediated by interfaces and DTOs rather than concrete classes or JPA entities.


```mermaid
flowchart TD
    UI["UI Layer\nJavaFX Controllers · FXML Views · Alert System\nInputValidator · SystemTrayIntegration"]
    SVC["Service Layer\nIAdminService · IPatientService · IAppointmentService\nBusiness Logic · DTO Mapping · Exception Translation"]
    REPO["Repository Layer\nIAdminRepository · IPatientRepository · IAppointmentRepository\nJPQL · JPA Criteria API · EntityManager"]
    INFRA["Infrastructure Layer\nDatabaseConfig · HikariCP · JPAUtil · Flyway · MySQL 8"]
    DI["Custom DI\nServiceLocator · @InjectService · DependencyInjector\nDependencyConfig"]
    TX["Transaction Layer\nTransactionRunner · TransactionalOperation"]

    UI -->|"calls service interfaces"| SVC
    SVC -->|"executes via TransactionRunner"| REPO
    REPO -->|"uses EntityManager"| INFRA
    DI -.->|"injects service singletons into controllers at scene load"| UI
    TX -.->|"owns EntityManager lifecycle per operation"| REPO
```

### Key Design Principles

| Principle                       | Application                                                                                   |
|---------------------------------|-----------------------------------------------------------------------------------------------|
| Layered architecture            | Hard boundary between UI, Service, Repository, and Infrastructure                             |
| DTO-based service boundary      | JPA entities (`Admin`, `Patient`, `Appointment`) never leave the service layer                |
| Interface-driven design         | Every service and repository is accessed through its interface                                |
| Explicit transaction management | `TransactionRunner` owns all `EntityManager` lifecycles; repositories are stateless           |
| Custom DI                       | `ServiceLocator` + `@InjectService` + `DependencyInjector` replace any external IoC container |
| Rich domain model               | Business invariants and validation are enforced inside the entity constructors                |




---




## Application Startup Sequence


`ImplantTrackerApp.start()` first calls `AppConfig.load()`, because nothing else can start without the database settings. If the config file is missing or incomplete, `StartupErrorAlert` explains the problem and the application exits. A missing file is created from a template first, so the user only has to fill it in.

All I/O-bound startup work (connection pool creation, Flyway migration, EntityManagerFactory creation, dependency wiring) runs on a Java 21 virtual thread to keep the splash screen responsive. Results are posted back to the JavaFX Application Thread via Platform.runLater().

During stop(), ImplantTrackerApp calls BackgroundExecutor.shutdown() to wait for running background tasks. Then it calls JPAUtil.shutdown() and DatabaseConfig.closeDataSource() to release the connection pool and Hibernate resources cleanly.
```mermaid
flowchart TD
    A["Launcher.main()"] --> B["Application.launch(ImplantTrackerApp)"]
    B --> C["ImplantTrackerApp.start(primaryStage)"]
    C --> D["FatalExceptionHandler.initialize()\n(FX thread + default uncaught handler)"]
    D --> CFG{"AppConfig.load() succeeds?"}
    CFG -->|"No"| CFGERR["StartupErrorAlert.showConfigError()\n→ Platform.exit()"]
    CFG -->|"Yes"| E["FontUtil.loadFonts()\n(Ubuntu font family)"]
    E --> F["FXMLLoader loads Launching.fxml\nLaunchingController obtained"]
    F --> G["primaryStage shown\n(transparent, undecorated)"]
    G --> H["Thread.startVirtualThread()"]

    subgraph VT["Virtual Thread (background)"]
        H --> DBI["DatabaseConfig.init(AppConfig.get())\n(creates the connection pool and Flyway)"]
        DBI --> I["DatabaseConfig.getFlyway().migrate()\n(Flyway applies pending SQL scripts)"]
        I --> J["JPAUtil.init()\n(HibernatePersistenceProvider builds EMF)"]
        J --> K["DependencyConfig.configureDependencies(emf)\n(wires all repositories and services into ServiceLocator)"]
        K --> L["DependencyInjector.injectDependencies(launchingController)\n(@InjectService fields populated via reflection)"]
        L --> M["Platform.runLater()"]
    end

    subgraph FXT["JavaFX Application Thread"]
        M --> N["launchingController.routeToInitialView(primaryStage)"]
        N --> O{adminRepository.count == 0?}
        O -->|"Yes — first run"| P["switchScene → AdminPanel\n(first admin registration)"]
        O -->|"No"| Q["switchScene → Login"]
        M --> R["UserAgentBuilder applies\nMaterialFX + MODENA theme globally"]
        FAIL["StartupErrorAlert.showStartupFailure()\n→ Platform.exit()"]
      end
  
    VT -.->|"on any exception"| FAIL

    C -->|"stop() on JVM shutdown"| S["BackgroundExecutor.shutdown()\nJPAUtil.shutdown()\nDatabaseConfig.closeDataSource()"]
```


---



## Custom Dependency Injection

The DI system consists of three classes and one annotation, built to replicate the core IoC pattern without pulling in a full framework.

```mermaid
flowchart LR
    DC["DependencyConfig\n(startup wiring)"]
    SL["ServiceLocator\n(singleton ConcurrentHashMap)"]
    DI["DependencyInjector\n(reflection injection)"]
    IS["@InjectService\n(field annotation)"]
    IC["InteractiveController.switchScene()"]

    DC -- "registerService(interface, impl)" --> SL
    DI -- "getService(fieldType)" --> SL
    DI -- "scans declared fields for" --> IS
    IC -- "DependencyInjector.injectDependencies(controller)" --> DI
```


The three components work together as follows:

`ServiceLocator` is a singleton registry. `DependencyConfig` Instantiates all concrete repository and service implementations, wires them together manually (constructor injection), and registers each implementation under its interface type in `ServiceLocator`. `DependencyInjector` reads `@InjectService`-annotated fields on any controller by reflection and sets them from the registry. `InteractiveController.switchScene()` calls `DependencyInjector.injectDependencies(controller)` immediately after loading every FXML ( each scene switch between interactive controllers [e.g. Login -> Home] ). `FXMLLoader` runs the controller's `initialize()` before the injection, so pages that need data at startup load it inside `Platform.runLater(...)`, when their services are ready. If a service is not registered, `ServiceLocator` throws an `IllegalStateException` that names it.


---


## Transaction Management

All persistence work runs inside a `TransactionRunner` callback. Neither service classes nor repositories contain any transaction code.


```mermaid
flowchart TD
    SVC["Service Method\n(e.g. AdminServiceImpl.register())"]
    TR_W["TransactionRunner\n.executeInTransaction(operation)"]
    TR_R["TransactionRunner\n.executeReadOnly(operation)"]
    EM["EntityManager\n(new instance per call)"]
    TX["EntityTransaction\ntx.begin()"]
    OP["TransactionalOperation lambda\n(repository calls here)"]
    REPO["Repository Method\n(receives the EntityManager)"]
    COMMIT["tx.commit()"]
    RB["JPAUtil.rollBackTransaction(tx)"]

    SVC -->|"write operation"| TR_W
    SVC -->|"read operation"| TR_R
    TR_W --> EM
    TR_R -->|"+ session.setDefaultReadOnly(true)"| EM
    EM --> TX
    TX --> OP
    OP --> REPO
    REPO -->|"result"| OP
    OP -->|"success"| COMMIT
    COMMIT -->|"returns T to caller"| SVC
    OP -->|"RuntimeException"| RB
    RB -->|"rethrows exception"| SVC
```


`TransactionalOperation<T>` is a `@FunctionalInterface` — service methods pass lambda expressions that are type-safe and composable without boilerplate. `executeReadOnly` unwraps the Hibernate `Session` to disable dirty checking, avoiding unnecessary snapshot comparisons on read-heavy queries.


---



## Domain Model

The three JPA entities are modelled as rich domain objects. Business invariants are enforced by private guard methods called from the constructors; the JPA-required no-arg constructors are PROTECTED to prevent external instantiation.

```mermaid
classDiagram
    direction LR

    class Admin {
        -Integer id
        -String username
        -String passwordHash
        -LocalDate createdAt
        -LocalDateTime lastLogin
        +Admin(rawUsername, passwordHash)
        -validateUsername(raw) String
        -validateHashPassword(hash) String
        +recordLogin() void
    }

    class Patient {
        -Integer id
        -Long citizenNumber
        -String fullName
        -Long phoneNumber
        -List~Appointment~ appointments
        +Patient(citizenNumber, fullName, phoneNumber)
        +modifyPatientFields(cn, name, phone) void
        -validateCitizenNumber(cn) Long
        -validateFullName(name) String
        -validatePhoneNumber(phone) Long
    }

    class Appointment {
        -Integer id
        -String description
        -LocalDate recordDate
        -String doctorName
        -String implantBrand
        -Boolean status
        -LocalDate scheduledDate
        -Patient patient
        +Appointment(desc, recDate, doc, brand, status, schedDate, patient)
        +modifyAppointmentFields(...) void
        +calculateRemainingForScheduleDate() Short
        -validateStatus(status) boolean
        -validateRecordDate(date) LocalDate
        -validateScheduledDate(date) LocalDate
    }

    Patient "1" --> "0..*" Appointment : OneToMany\nCascadeType.ALL\nFetchType.LAZY
    Appointment "0..*" --> "1" Patient : ManyToOne\nFetchType.EAGER
```

### Entity Validation Rules

**`Admin`**
- Username: not null, not blank, ≥ 5 characters; stored trimmed and lowercased.
- Password hash: not null, not blank, ≥ 50 characters (JBCrypt default output is 60 characters).
- `createdAt` and `lastLogin` are set automatically at construction time.

**`Patient`**
- Citizen number: exactly 11 decimal digits; parsed and stored as `Long`.
- Full name: 3–60 characters, not blank.
- Phone number: exactly 10 decimal digits; parsed and stored as `Long`.
- `modifyPatientFields()` is the single validation path shared by both the constructor and the update flow.

**`Appointment`**
- `status` **must be assigned first** inside `modifyAppointmentFields()` because the date validators read `this.status` to enforce cross-field consistency rules.
- If `status = false` (pending): `scheduledDate` must be strictly after `recordDate`.
- If `status = true` (notified): `recordDate` must not be in the future; `scheduledDate` must not be in the future.
- `calculateRemainingForScheduleDate()` returns a signed `short` representing days until `scheduledDate`; negative values indicate overdue appointments.

### Database Schema Mapping

| Entity        | Table          | Notable Constraints              |
|---------------|----------------|----------------------------------|
| `Admin`       | `admins`       | `username UNIQUE NOT NULL`       |
| `Patient`     | `patients`     | `citizen_number UNIQUE NOT NULL` |
| `Appointment` | `appointments` | `patient_id FK → patients(id)`   |

Schema is managed by Flyway versioned scripts under `src/main/resources/db/migration/`.

---

## Data Transfer Objects (DTOs)
Controllers do not receive or expose JPA entities directly. Service methods accept form DTOs and return view DTOs.

```mermaid
flowchart LR
    Controller["Controller"]
    FormDTO["Form DTO"]
    Service["Service"]
    Entity["JPA Entity"]
    ViewDTO["View DTO"]

    Controller --> FormDTO
    FormDTO --> Service
    Service --> Entity
    Entity --> Service
    Service --> ViewDTO
    ViewDTO --> Controller
```

All DTOs are immutable ; every field is `final`, no setters are provided, and instances are constructed in a single expression at the service layer.

DTO groups:

| DTO                             | Purpose                                                     |
|---------------------------------|-------------------------------------------------------------|
| `AdminFormDTO`                  | Login and admin registration credentials.                   |
| `AdminViewDTO`                  | Safe admin table projection without password hash.          |
| `PatientFormDTO`                | Raw patient form input.                                     |
| `PatientViewDTO`                | Patient table/list projection.                              |
| `AppointmentFormDTO`            | Raw appointment form input.                                 |
| `AppointmentViewDTO`            | Appointment projection joined with patient data.            |
| `AlarmedAppointmentDTO`         | Pending appointment whose scheduled date is due or overdue. |
| `UpcomingAppointmentDTO`        | Pending future appointment with countdown data.             |
| `AppointmentReminderSummaryDTO` | Aggregate containing alarmed and upcoming reminder lists.   |

This boundary prevents UI code from depending on Hibernate persistence state and prevents accidental lazy loading outside a transaction.


---

## Layer Details




## 1-) Infrastructure Layer

> This layer owns all persistence bootstrapping.

```mermaid
flowchart TB
    subgraph Infrastructure
        AC["AppConfig\n(config.properties)"]
        DC["DatabaseConfig\n(init at startup)"]
        HC["HikariDataSource\n(pool: max=10, idle=5)"]
        FW["Flyway\n(db/migration/*.sql)"]
        CPUI["CustomPersistenceUnitInfo\nimplements PersistenceUnitInfo"]
        JPU["JPAUtil"]
        EMF["EntityManagerFactory\n(HibernatePersistenceProvider)"]
        TX["TransactionRunner"]
    end

    DB[(MySQL Database)]

    AC -- "database settings" --> DC
    DC -- "creates" --> HC
    DC -- "creates" --> FW
    HC -- "DataSource" --> CPUI
    CPUI -- "PersistenceUnitInfo" --> JPU
    JPU -- "creates" --> EMF
    EMF -- "creates EntityManagers" --> TX
    HC -- "JDBC connections" --> DB
    FW -- "applies migrations" --> DB
```

- **AppConfig** : Loads `config.properties` once at startup and offers typed getters. The file lives outside the JAR: the `implant.config` system property can name its path, otherwise `AppConfig` uses `%ProgramData%\ImplantTracker` on Windows and `~/.config/implant-tracker` (or `$XDG_CONFIG_HOME/implant-tracker`) elsewhere. A missing, unreadable or incomplete file causes a `ConfigurationException`. `AppConfig.get()` returns the loaded settings, and `AppConfig.find()` returns an `Optional` for code that can run before loading, such as the crash alert.

- **DatabaseConfig** : `DatabaseConfig.init(AppConfig)` creates a `HikariDataSource` and a `Flyway` instance from the loaded settings. Both are exposed as static singletons for the lifetime of the application. It is an explicit call instead of a `static {}` block, so a connection failure reaches `ImplantTrackerApp` as a normal exception and not as an `ExceptionInInitializerError`. `closeDataSource()` is called during `ImplantTrackerApp.stop()`.

 - **CustomPersistenceUnitInfo** : A programmatic implementation of the JPA `PersistenceUnitInfo` SPI, eliminating the need for a `META-INF/persistence.xml` in production. It declares `RESOURCE_LOCAL` transactions, returns `DatabaseConfig.getDataSource()` as the non-JTA data source, and explicitly lists all three managed entity class names.

- **JPAUtil** : `JPAUtil.init()` builds the `EntityManagerFactory` once at startup, using `HibernatePersistenceProvider` and `CustomPersistenceUnitInfo`. Hibernate settings are passed as a `Map`. `getEntityManagerFactory()` returns this instance, and `shutdown()` closes it during `ImplantTrackerApp.stop()`.
`rollBackTransaction()` is a static helper that safely rolls back a transaction only if it is non-null and still active.

- **BackgroundExecutor** : Holds one virtual thread executor for background work that must finish before the database is closed. `ImplantTrackerApp.stop()` calls `shutdown()` first, which waits for running tasks.

### HikariCP Configuration

| Property            | Value      | Notes                             |
|---------------------|------------|-----------------------------------|
| `maximumPoolSize`   | 10         | Maximum concurrent connections    |
| `minimumIdle`       | 5          | Connections kept warm             |
| `idleTimeout`       | 300 000 ms | Idle connection eviction          |
| `connectionTimeout` | 10 000 ms  | Max wait when acquiring from pool |


---

## 2-) Repository Layer

> Repositories are **stateless** and **transaction-agnostic**. Every public method accepts an `EntityManager` as a parameter — repositories never open, commit, or roll back transactions themselves.

### Query Strategies

| Repository                  | Method                         | Strategy                                                                                        |
|-----------------------------|--------------------------------|-------------------------------------------------------------------------------------------------|
| `AdminRepositoryImpl`       | `save`, `delete`, `getAll`     | Standard `em.persist` / `em.remove` / JPQL                                                      |
| `AdminRepositoryImpl`       | `findByUsername`               | JPQL + `setMaxResults(1)`                                                                       |
| `AdminRepositoryImpl`       | `updateLastLogin`              | **Bulk JPQL UPDATE** — bypasses the persistence context to avoid loading the entity             |
| `AppointmentRepositoryImpl` | `getAppointmentsForRecordDate` | JPQL + `JOIN FETCH a.patient`                                                                   |
| `AppointmentRepositoryImpl` | `getNotifiedAppointments`      | JPQL + `JOIN FETCH` + `setFirstResult` / `setMaxResults` (pagination)                           |
| `AppointmentRepositoryImpl` | `getPendingAppointmentsUpTo`   | **Criteria API** — dynamically constructs a range predicate + inner fetch join                  |
| `AppointmentRepositoryImpl` | `getAppointmentsForPatient`    | JPQL + **EntityGraph** hint — eager-fetches `patient` to prevent N+1                            |
| `PatientRepositoryImpl`     | `findByFieldPaginated`         | Criteria API — dynamic field selection (fullName or citizenNumber), `LIKE` predicate, paginated |
| `PatientRepositoryImpl`     | `countSearchResults`           | Criteria API — count query matching the same predicate                                          |

---

## 3-) Service Layer

> The service layer contains application's business logic. It also centralizes transaction execution (via `TransactionRunner`), DTO mapping, exception translation, and logging.


### Admin Service

`AdminServiceImpl` implements:
- admin registration
- admin login
- admin list retrieval
- admin count retrieval
- admin deletion

Key behavior:
- hashes raw passwords through `PasswordHasher`
- verifies credentials with BCrypt
- normalizes usernames for login and deletion
- updates `lastLogin` on successful login
- maps duplicate username constraints to `DuplicateAdminException`
- maps authentication failure to `AuthenticationException`
- returns `AdminViewDTO` instead of exposing password hashes

### Patient Service

`PatientServiceImpl` implements:
- patient creation
- patient deletion
- patient update
- patient count retrieval
- paginated patient search
- search result count retrieval
- lookup of internal patient ID by citizen number

Key behavior:
- delegates validation to the `Patient` entity
- converts duplicate citizen number constraints to `DuplicatePatientException`
- keeps pagination validation in the service layer
- returns `PatientViewDTO` projections
- uses the patient citizen number as the user-facing identity and the database ID internally

### Appointment Service

`AppointmentServiceImpl` implements:
- appointment creation
- appointment deletion
- appointment update
- appointment detail lookup
- appointment count by status
- calendar date lookup
- appointment lookup by patient
- paginated notified appointment history
- reminder summary aggregation
- overlap count by doctor and scheduled date
- scheduled date calculation

Key behavior:
- creates appointments using a patient reference from the `EntityManager`
- maps appointment entities into view/reminder DTOs
- separates pending and notified appointment workflows through the `status` flag
- groups overdue/due appointments and upcoming appointments for the dashboard
- uses repository queries with eager fetches or entity graphs where patient data is needed

---

## 4-) UI Layer


### Controller Hierarchy

Inheritance relationship between controllers:

```mermaid
classDiagram
    class BaseController {
        <<abstract>>
        +SCREEN_WIDTH double
        +SCREEN_HEIGHT double
        #curveEdgesOnRegion(region, arcW, arcH)
        #enableWindowDraggingOnPane(titlePane)
        #enableHideToTrayOnButton(button)
        #enableCloseOnButton(button)
        #enableResizeWindowOnButtons(min, max)
        #enableToTaskBarOnButton(button)
        #disposeTitleBarEventHandlers()
    }

    class AlertController {
        <<abstract>>
        +setupAlertLabels(alert)
        +getResult() Boolean
        #getTitleLabel() Label
        #getHeaderLabel() Label
        #getBodyLabel() Label
    }

    class InteractiveController {
        <<abstract>>
        #switchScene(stage, viewFile)
        #switchScene(stage, viewFile, dto)
        #popUpAlert(alert) Boolean
        #playSound(fileName)
        #disposeEventHandlers()*
    }

    BaseController <|-- AlertController
    BaseController <|-- InteractiveController

    AlertController <|-- ApprovedAlertController
    AlertController <|-- ConfirmationAlertController
    AlertController <|-- ErrorAlertController
    AlertController <|-- WarningAlertController
    AlertController <|-- AuthenticationAlertController

    InteractiveController <|-- LaunchingController
    InteractiveController <|-- LoginController
    InteractiveController <|-- HomeController
    InteractiveController <|-- InsertionController
    InteractiveController <|-- AlterationController
    InteractiveController <|-- HistoryController
    InteractiveController <|-- AdminPanelController
```



#### **Base Controller**

`BaseController` contains shared window behavior:

- custom title bar dragging
- close, minimize, maximize, and taskbar behavior
- hide-to-tray behavior through `SystemTrayIntegration`
- rounded region clipping
- deterministic cleanup of title-bar handlers

#### **Interactive Controller**

`InteractiveController` contains shared application navigation and dialog behavior:

- loads views from the `ViewFile` enum
- switches scenes safely
- injects dependencies into newly loaded controllers
- preloads appointment data into alteration views when needed
- opens custom alert dialogs
- plays alert sounds
- requires subclasses to dispose controller-specific event handlers




#### **Interactive Views**

| Controller             | Role                                                                                                      |
|------------------------|-----------------------------------------------------------------------------------------------------------|
| `LaunchingController`  | Loading animation and initial route decision based on admin count.                                        |
| `LoginController`      | Admin authentication, login attempt tracking, route to home or admin panel.                               |
| `HomeController`       | Main dashboard: calendar, pending appointments, reminder tables, patient search, deletion and navigation. |
| `InsertionController`  | Add new patient, select existing patient, create appointment, configure dropdown options.                 |
| `AlterationController` | Update selected patient or appointment data.                                                              |
| `HistoryController`    | View notified appointment history, search patients, pagination, delete notified appointments.             |
| `AdminPanelController` | Register/delete admins, list admins, backup database, export logs, navigate to home/login.                |




### Alert System

The application uses a custom alert mini framework instead of the built-in JavaFX Alert dialog, enabling full visual control with MaterialFX & CSS styling and custom title bars rather than OS specific title bars.
Each alert is backed by its own FXML, controller, and sound — triggered through a single popUpAlert(alert) call from `Interactive controllers`.

```mermaid
flowchart LR
    C["InteractiveController\n(caller)"]
    A["Alert\n(data carrier)"]
    AT["AlertType\n(FXML + sound enum)"]
    AC["AlertController\n(abstract)"]
    FX["JavaFX Stage\n(modal or non-modal)"]

    C -- "new Alert.Builder(AlertType.ERROR).title(...).build()" --> A
    A -- "getAlertType()" --> AT
    AT -- "getFxmlFile()" --> AC
    AT -- "getSoundFile() → MediaPlayer" --> FX
    AC -- "setupAlertLabels(alert)" --> FX
    C -- "popUpAlert(alert) → Boolean" --> FX
```

Alert variants and their behaviour:

| AlertType        | Blocking (Modal) | Returns      | Use case                                         |
|------------------|------------------|--------------|--------------------------------------------------|
| `ERROR`          | No               | `false`      | Service failure, validation error                |
| `WARNING`        | No               | `false`      | Non-critical advisory / Alarmed appointment info |
| `APPROVED`       | No               | `false`      | Operation success confirmation                   |
| `CONFIRMATION`   | Yes              | `true/false` | Destructive action consent (delete)              |
| `AUTHENTICATION` | Yes              | `true/false` | Re-auth before sensitive action                  |



### Memory Leak Prevention

JavaFX has no built-in lifecycle hook for when a controller is replaced during a scene switch. Event handlers registered on UI nodes (buttons, text fields, table views) hold a strong reference back to their controller, which prevents the old controller — and the entire object graph it carries — from being garbage collected after navigation.

The project solves this with a two-layer manual dispose pattern built into `BaseController` and `InteractiveController`.

#### The Problem

```mermaid
flowchart LR
    BTN["MFXButton\n(UI node)"]
    HANDLER["onAction handler\n(lambda closure)"]
    CTRL["Controller instance\n(HomeController, etc.)"]
    FIELDS["@FXML fields\nservice references\nlisteners..."]

    BTN -- "holds" --> HANDLER
    HANDLER -- "captures" --> CTRL
    CTRL -- "holds" --> FIELDS
```

Even after `switchScene()` loads a new FXML, if the outgoing button's `onAction` still holds a closure referencing the old controller, the entire controller object graph remains reachable and cannot be collected by the GC.

#### Layer 1 — Title-bar handler cleanup (`BaseController`)

`BaseController` maintains a `List<Runnable> titleBarEventHandlerRemovers`. Every `enableX()` helper method does two things in one call: registers the handler on the control, and appends a remover lambda — a lambda that sets the same handler back to `null` — to the list.

```java
// Inside enableCloseOnButton(MFXButton closeButton):
closeButton.setOnAction(e -> {
    Stage stage = (Stage) closeButton.getScene().getWindow();
    stage.close();
});
titleBarEventHandlerRemovers.add(() -> closeButton.setOnAction(null));
```

`disposeTitleBarEventHandlers()` runs every remover in the list and clears it. The closure reference from the button back to the controller is severed.

This co-location design means adding a new window behavior never requires touching a separate teardown method — the cleanup is always registered at the same call site as the handler itself.

#### Layer 2 — Controller-specific handler cleanup (`InteractiveController`)

`InteractiveController` declares `disposeEventHandlers()` as an abstract method. Each subclass overrides it to release every listener it registered beyond the title-bar helpers:

- **`InputValidator` removers** — `InputValidator.register()` returns a `Runnable` that calls `textProperty().removeListener(listener)`. Controllers store this runnable and invoke it here.
- `setOnMouseClicked handlers` — mouse click handlers on `TableView` and `ListView` nodes are set to `null`.
- **`Timeline` animations** — e.g., `LaunchingController` pauses and stops its dot-animation timeline.
- **Any other scene-local handlers** — tab pane listeners, combo box listeners, and so on.

#### Trigger point — `switchScene()`

Both cleanup layers are called unconditionally at the very start of `InteractiveController.switchScene()`, before a single line of new-scene loading begins:

```java
protected void switchScene(Stage stage, ViewFile viewFile, ...) {
    disposeTitleBarEventHandlers();   // Layer 1 — BaseController
    disposeEventHandlers();           // Layer 2 — subclass override
    // ... load new FXML, inject dependencies, set new Scene
}
```

After both calls complete, no UI control in the outgoing scene retains a reference to the old controller, making the controller and its entire object graph eligible for being garbage collected by JVM.

```mermaid
flowchart TD
    TRIGGER["switchScene() invoked\n(scene transition requested)"]
    L1["disposeTitleBarEventHandlers()\nBaseController\n→ runs all remover lambdas\n→ clears the remover list"]
    L2["disposeEventHandlers()\nSubclass override\n→ nulls InputValidator removers\n→ removes selection listeners\n→ stops Timeline animations"]
    GC["Old controller + object graph\nno longer reachable\n→ eligible for GC"]
    LOAD["Load new FXML\n→ inject dependencies into new controller\n→ set new Scene on Stage"]

    TRIGGER --> L1
    L1 --> L2
    L2 --> GC
    L2 --> LOAD
```




### UI Utilities And Helpers



### `InputValidator`

`InputValidator` attaches a `ChangeListener<String>` to any `TextInputControl` and toggles three CSS style classes based on a caller-supplied `Predicate<String>`:

| CSS Style Class       | Meaning                                                                                 |
|-----------------------|-----------------------------------------------------------------------------------------|
| `invalid-input`       | Current value fails the predicate                                                       |
| `valid-input`         | Current value passes the predicate , matches the original data                          |
| `changed-valid-input` | Current value passes the predicate but differs from the original (alteration mode only) |

The method returns a `Runnable` that removes the listener when called, which subclasses invoke from `disposeEventHandlers()` to avoid listener accumulation.



### `SystemTrayIntegration`

Bridges JavaFX `Stage` hiding with the AWT `SystemTray`. A single static `TrayIcon` is registered with a right-click `PopupMenu` ("Show" / "Exit") and a double-click restore listener. `Platform.setImplicitExit(false)` keeps the JVM alive when the window is hidden. `removeTrayIcon()` resets the static field so `setup()` can register a new icon on subsequent hide operations.




### `TextFormatterUtil`

Provides reusable `TextFormatter` configurations for JavaFX input fields:
- `setNumericTextFormatter()` — restricts input to digits up to a max length with optional leading-zero prevention.
- `setPhoneNumberFormatter()` — formats a 10-digit phone number as `3-3-2-2` with spaces as the user types, with smart backspace handling that also removes the preceding space character.
- `formatPhoneNumber(Long)` — formats a stored phone number for display.










---



## Error Handling Strategy


### `Caught Exceptions`

All custom exceptions are `RuntimeException` subtypes, consistent with Spring-style unchecked service exceptions. Controllers catch specific types to produce user-friendly alert dialogs; any unhandled exception propagates to `FatalExceptionHandler`.

```mermaid
flowchart TD
    RE["RuntimeException"]
    SE["ServiceException\nwraps infrastructure failures\nwith a user-facing Turkish message"]
    AE["AuthenticationException\nfixed message — does not reveal\nwhether username or password was wrong"]
    DAE["DuplicateAdminException\nfixed message — username already exists"]
    DPE["DuplicatePatientException\ncaller-supplied message — includes conflicting citizen number"]
    CE["ConfigurationException\nconfig file missing, unreadable or incomplete\ncarries the file path and the reason"]
    IAE["IllegalArgumentException\nused for domain validation failures\npropagated directly from entity or service"]

    RE --> SE
    RE --> AE
    RE --> DAE
    RE --> DPE
    RE --> CE
    RE --> IAE
```



The general flow is:

1. Entities throw IllegalArgumentException for invalid domain state.
2. Repositories allow persistence exceptions to propagate.
3. Services translate known persistence exceptions into application exceptions.
4. Controllers catch service/domain exceptions and display localized , user informative alerts.
5. `ImplantTrackerApp` catches startup failures. `StartupErrorAlert` explains config file problems and known database connection errors, and shows the general crash alert for everything else.
6. Uncaught errors on any thread are handled by `FatalExceptionHandler`, which shows the general crash alert.




### `Uncaught Exceptions`

#### **FatalExceptionHandler.java**

Installed in `ImplantTrackerApp.start()` before any background work begins. It registers:

1. **FX thread handler** — `Thread.currentThread().setUncaughtExceptionHandler()` — ignores `IllegalArgumentException` and `IndexOutOfBoundsException` errors that started in MaterialFX code and logs them as a warning. Every other error is logged and shows a crash dialog.
2. **Default handler** — `Thread.setDefaultUncaughtExceptionHandler()` — catches anything escaping background threads and posts a crash dialog via `Platform.runLater()`.

Both handlers call `JavaFXUtil.popAppCrashAlert()` (which adds the support email from `AppConfig` if `dev.email` is set) and then `Platform.exit()`.




---


## Asynchronous Threading Model

JavaFX requires UI updates to run on the JavaFX application thread. The project follows that rule by running blocking work on `virtual threads` or `CompletableFuture` executors and then returning to the UI thread with `Platform.runLater`.

Examples:

- On startup, The entire database initialization block in `ImplantTrackerApp.start()` runs on a virtual thread via `Thread.startVirtualThread(...)`. This keeps the JavaFX Application Thread free to render the splash screen while Flyway, JPA, and dependency wiring complete. All UI updates after initialization are posted back with `Platform.runLater(...)`. 
- Login authentication runs on a virtual thread
- Dashboard calendar and table loading use `CompletableFuture.supplyAsync` with the shared `BackgroundExecutor`
- Reminder counts and patient counts are loaded asynchronously
- Database backups run on `BackgroundExecutor`, so closing the application waits for a running backup
- `HomeController` caches registered appointment days per `YearMonth` in a `ConcurrentHashMap`. Calendar navigation for already-viewed months renders synchronously from cache, skipping the service call entirely. The cache is cleared on any mutation via `refreshPage()`.
- Callers of `handleDayCellClick` chain `.thenRun()` callbacks to coordinate sequential async operations — for example, user clicks on `UpcomingAppointmentsTable`'s appointment row and that appointment row selection on `AppointmentTable` occurs only after the async table load (`loadAppointmentTableByDate()`) has completed.

```mermaid
sequenceDiagram
    participant UI as JavaFX Thread
    participant BG as Virtual Thread / CompletableFuture
    participant Service
    participant DB as Database

    UI->>BG: start background task
    BG->>Service: call service method
    Service->>DB: execute transactional query
    DB-->>Service: result
    Service-->>BG: DTO result
    BG->>UI: Platform.runLater
    UI->>UI: update controls and tables
```


This pattern keeps the window responsive while these queries run. The other database calls in the controllers (search, saving, deleting, the history page and the admin list) still run on the JavaFX thread. With a healthy database they take milliseconds; when the database cannot be reached, each one blocks the window for up to `connectionTimeout` (10 seconds).


---


## Security Design

The project keeps password handling behind the `PasswordHasher` abstraction.

```mermaid
flowchart LR
    AdminFormDTO["AdminFormDTO raw password"]
    AdminService["AdminServiceImpl"]
    Hasher["PasswordHasher"]
    BCrypt["JBCryptPasswordHasher"]
    AdminEntity["Admin passwordHash"]
    DB[("admins.password_hash")]

    AdminFormDTO --> AdminService
    AdminService --> Hasher
    Hasher --> BCrypt
    BCrypt --> AdminEntity
    AdminEntity --> DB
```

Security-related decisions:

- Raw passwords are accepted only at the form DTO/service boundary
- Password hashes are created with BCrypt
- BCrypt cost factor is `12`
- Password hashes are never exposed through `AdminViewDTO`
- Login failure uses a single authentication exception for both missing user and wrong password
- After 5 consecutive authentication failures, `LoginController` calls `Platform.exit()` and logs the event, preventing brute-force attempts at the UI level.
- Admin panel access from `LoginController` require authentication through a modal authentication alert
- The login protects the app's screens, not the database. Anyone who can start the app can also read the credentials in `config.properties`; see [`DECISIONS.md`](DECISIONS.md#why-does-the-configuration-live-outside-the-jar)


---

## Testing Strategy

Tests are split into two categories with distinct conventions and infrastructure.


```mermaid
flowchart LR
    subgraph Unit Tests ["Unit Tests (*Test.java)"]
        UT["JUnit 5 + Mockito + AssertJ\nNo database · Mocked repositories\nTests: service business logic\nand entity validation rules"]
    end
    subgraph Integration Tests ["Integration Tests (*IT.java)"]
        IT["JUnit 5 + H2 in-memory\nReal Hibernate/JPA stack\nTests: repository queries\nand service-repository integration"]
    end
```

### `Unit Tests`

No database involved. Service implementations are tested with all dependencies mocked via Mockito.


### `Integration Tests`

Two persistence units are defined:

- **`test`** — H2 in-memory, `hibernate.hbm2ddl.auto=create-drop`. Used for all repository and
  service integration tests. Schema is created fresh at `@BeforeAll` and dropped after all tests.
- **`broken`** — H2 in-memory without a valid dialect property. Used specifically to simulate
  infrastructure failures and verify that service implementations translate them into
  `ServiceException`.


### Maven Commands

```bash
# On Windows, run .\mvnw.cmd instead of ./mvnw

# Unit tests only (no database required)
./mvnw test

# Unit tests + integration tests (no external database required; H2 is embedded)
./mvnw verify

# Skip all tests (not recommended)
./mvnw clean package -DskipTests
```


### Test Naming Convention

All test method names follow the pattern: `methodName_whenCondition_thenExpectedBehavior`.
Nested `@Nested` classes group tests by method or scenario.

---



## Build And Packaging Pipeline

The build pipeline has three stages: compile, shade, and package.

```mermaid
flowchart LR
    SRC["Source\n.java + resources"] -->|"maven-compiler-plugin"| CLASSES["Compiled\n.class files"]
    CLASSES -->|"maven-shade-plugin"| FAT["Shaded fat JAR\n(all deps bundled)\ntarget/implant_tracker-1.0.0-shaded.jar"]
    FAT -->|"copied to"| INPUT["target/jpackage-input/"]
    INPUT -->|"jpackage-maven-plugin\n+ Java runtime"| PKG["Native installer"]
```

**Maven profiles**

| Profile | Platform                    | Output                                        |
|---------|-----------------------------|-----------------------------------------------|
| `msi`   | Windows (requires WiX 3.11) | `target/dist/Implant Takibi-1.0.0.msi`        |
| `deb`   | Debian / Ubuntu             | `target/dist/implant-takibi_1.0.0_amd64.deb`  |
| `rpm`   | Red Hat / Fedora            | `target/dist/implant-takibi-1.0.0.x86_64.rpm` |

The native installer bundles a Java runtime, so end users do not need Java installed. `jpackage` builds this runtime with `jlink` from the JDK's default set of modules. It is not trimmed to the modules the app uses; see [`DECISIONS.md`](DECISIONS.md#why-i-didnt-package-the-app-using-jlinks-custom-jre).

The `Launcher` class provides a plain `main()` entry point that delegates to `Application.launch()`. This workaround is necessary because JavaFX requires the main class to not extend `Application` directly when running from a shaded JAR without module path awareness.





















