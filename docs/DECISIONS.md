# Design Decisions — İmplant Takibi (Implant Tracker)

> The technical *how* — package structure, layer responsibilities, diagrams — lives in [`ARCHITECTURE.md`](ARCHITECTURE.md). This file is the *why*, including the parts where I changed my mind halfway through.

---

## Table of Contents

- [From a Favor to a Learning Project](#from-a-favor-to-a-learning-project)
- [Why Layered Architecture?](#why-layered-architecture)
- [Why Manual Dependency Injection and Transaction Management Instead of Spring Boot?](#why-manual-dependency-injection-and-transaction-management-instead-of-spring-boot)
- [Why MySQL (Instead of SQLite)?](#why-mysql-instead-of-sqlite)
- [Why Does the Configuration Live Outside the JAR?](#why-does-the-configuration-live-outside-the-jar)
- [Why Mostly Pure JPA, with a Few Hibernate Exceptions?](#why-mostly-pure-jpa-with-a-few-hibernate-exceptions)
- [Why Is There a Dedicated "Broken" Persistence Unit?](#why-is-there-a-dedicated-broken-persistence-unit)
- [Why Rich Domain Model Over Anemic Domain Model?](#why-rich-domain-model-over-anemic-domain-model)
- [Why DTOs Instead of Entities on the Controller Layer?](#why-dtos-instead-of-entities-on-the-controller-layer)
- [Why I Haven't Used DTO Projection on the Repository Layer?](#why-i-havent-used-dto-projection-on-the-repository-layer)
- [Why Logging Happens at the Service Layer?](#why-logging-happens-at-the-service-layer)
- [Why MVC Over MVVM?](#why-mvc-over-mvvm)
- [Why Is There Validation on Controllers?](#why-is-there-validation-on-controllers)
- [Why a Custom Alert System?](#why-a-custom-alert-system)
- [Why a Two-Layer Dispose Pattern on Controllers?](#why-a-two-layer-dispose-pattern-on-controllers)
- [Why Are There Exception Filters on FatalExceptionHandler.java?](#why-are-there-exception-filters-on-fatalexceptionhandlerjava)
- [Why I Haven't Tested the Controller Layer?](#why-i-havent-tested-the-controller-layer)
- [Why Does Launcher.java Exist?](#why-does-launcherjava-exist)
- [Why I Didn't Package the App Using jlink's Custom JRE?](#why-i-didnt-package-the-app-using-jlinks-custom-jre)

---

## From a Favor to a Learning Project

This project exists because of a need a close acquaintance of mine had. Since my interest was in backend development, I was thinking about building both a desktop GUI and a web app in Java. The backend I'd write with Spring Boot was meant to be consumed by both the GUI and a future web frontend. Since the desktop GUI was the priority, I started there, with JavaFX. And because my acquaintance's need was urgent, I coded the first version with zero concern for maintainability or scalability — it just needed to work.

Once the project reached MVP (Minimum Viable Product) state, I delivered it to the clinic, and only after that did some of my own goals start to shift. While building it, I'd realized just how many gaps I had in my own knowledge, so I started focusing on learning as many concepts as I could, as deeply as I could.

After migrating the project from JDBC to Hibernate (leaning on pure JPA features where possible), Spring's `@Transactional` annotation caught my attention. After digging into it a bit, I decided I wanted to manage entity managers and transactions manually myself, inside my own project. I knew that wrestling with entity lifecycles and transaction boundaries in an offline desktop app was about as easy a starting point as I'd ever find for learning this — and that's exactly why I wanted to start there.

Still, I was confused about one specific thing: where was I actually supposed to manage these transactions? `@Transactional` lives at the service layer in Spring, but I'd be doing this by hand, and I'd always assumed the repository layer's job was data access — so with my rookie logic, I figured transaction management belonged there instead. A bit more research set me straight: it had to live in the service layer.

Chasing that question down a rabbit hole is what led me to architecture and design patterns I'd never properly looked at before. That got me genuinely excited — for the first time, building this felt less like being a code monkey and more like being an engineer. From that point on, instead of the Spring Boot backend I'd originally sketched out, I dropped the idea of a shared module and a backend serving two different consumers, partly so I could actually understand what Spring Boot does and why it matters — and built my own miniature dependency injection framework with its own IoC container instead.

---

## Why Layered Architecture?

-> I asked an AI model for some statistics on which architectures are most common in the Spring Boot ecosystem, and after digging into it a bit, I was torn between layered architecture and hexagonal architecture for this project. I ended up checking public repositories on GitHub myself and noticed layered architecture used far more often. Hexagonal architecture also separates concerns well, but it would have meant adding more interfaces and adapters than I actually needed for a project this size. Layered architecture, on the other hand, is easy to understand and explain: the repository layer only cares about accessing data, the service layer holds all the business logic, and the service layer hands the controller layer the final, intended state of that data so it can be displayed. Each layer stays focused on one purpose, which also makes testing much easier.

---

## Why Manual Dependency Injection and Transaction Management Instead of Spring Boot?

-> When I was sketching the project out on paper, my plan was to build both a desktop GUI and a full web app, split across three modules: `implant-tracker-javafx`, `implant-tracker-springboot`, and `implant-tracker-commons` — with shared classes like services, repositories, entities, and DTOs living in the commons module, and a Spring Boot backend serving both consumers.

I later split that plan into two phases and pushed the web app into "phase two." For phase one, the goal changed from "ship a finished web + desktop product" to "learn, practice, and apply" — the GUI app was always going to be a real, finished product on its own anyway, so there was no rush on the rest.

That shift is also the real reason there's no Spring Boot anywhere in this codebase. Spring Boot is, at its core, a web application framework — it assumes a servlet container and an HTTP request/response lifecycle that a JavaFX desktop app simply doesn't have. But beyond that mismatch, I specifically wanted to learn what Spring actually does under the hood before reaching for it. So instead of pulling in the framework, I built my own miniature IoC container and dependency injection mechanism, and managed JPA transactions by hand. That gave me an excuse to implement the singleton pattern properly, write my own custom annotation (`@InjectService`), and design my own functional interface (`TransactionalOperation`) — which taught me far more about *why* Spring does things the way it does than just sprinkling `@Autowired` and `@Transactional` around ever would have.

---

## Why MySQL (Instead of SQLite)?

-> Most desktop GUI apps reach for SQLite, since it's easy to set up from the user's side — it's just an embedded database file bundled with the app. My main reason for choosing MySQL instead goes back to the plan I mentioned in [the motivation section above](#from-a-favor-to-a-learning-project): one database meant to serve both the desktop app and the web app I'd originally planned to build alongside it, a decision explained more in [why I went with manual DI and transaction management](#why-manual-dependency-injection-and-transaction-management-instead-of-spring-boot). At the dental clinic, the idea was that MySQL and that web app would run from the clinic's PC, while admins — most likely the front-desk staff or the doctors themselves — could reach the web app from their own phones.

Second, Hibernate and Flyway work flawlessly with MySQL, but not nearly as cleanly with SQLite — some of the SQL features Flyway's migrations lean on, and some Hibernate dialect behavior, just aren't there in SQLite. And since one of my goals was learning tools that are actually used in the industry, MySQL and Hibernate's own query DSL were the obvious pick. I'd also just finished a MySQL course on Udemy and wanted an excuse to actually apply what I'd learned instead of letting it go stale.

---

## Why Does the Configuration Live Outside the JAR?

-> At first, `config.properties` sat in `src/main/resources`. It was gitignored, so it never reached GitHub, but Maven copies that whole folder into the JAR. Every installer I built contained my own database user and password, and a JAR is just a ZIP file that anyone can open. It also meant that nobody could change the database settings without rebuilding the app. That worked for one clinic, but not for a public release.

Now the app reads the file from a fixed place outside the build: `%ProgramData%\ImplantTracker` on Windows, so all accounts on the computer share one file, and `~/.config/implant-tracker` on Linux. On the first start, the app creates the file from a template and asks the user to fill it in. `pom.xml` also excludes the file from the build, so I can't package it by accident again.

This keeps my credentials out of the installer, but it doesn't hide a clinic's credentials from the people who use the app. The app connects to MySQL directly and runs with the rights of the logged-in Windows user, so anyone who can start it can also read the file. The login screen protects the app, not the database: with the password from that file, someone can skip the app and open the data in any MySQL client. Encrypting the password in the file wouldn't change much, because the key would have to ship with the app.

For a desktop app on a clinic's computer, I accept that gap and limit the damage instead: the app has its own MySQL user, which can connect only from the same computer and can reach only this database ([README, step 2](../README.md#2-create-the-database)). Two things would really close it: a server between the app and the database, so the credentials never reach the user's computer, or encrypting the database password with a key derived from the admin's login password, so the file is useless without that login. Both are much bigger changes than this app needs today.

---

## Why Mostly Pure JPA, with a Few Hibernate Exceptions?

-> Since the priority here was educational, I actually started with raw JDBC and prepared statements against MySQL — that's still sitting in my very first commit, if you go back far enough. I later moved to Hibernate, since it's the most widely used JPA implementation in the industry.

My intention was to stick to pure JPA as much as possible: I wanted the persistence layer to stay implementation-agnostic, and I wanted to actually learn the JPA spec itself, not just Hibernate's extensions to it. But a couple of JPA's own limitations got in the way:

- JPA gives you no built-in way to mark an `EntityManager` or transaction as read-only. That's the only reason `TransactionRunner` has to drop down to `em.unwrap(org.hibernate.Session.class).setDefaultReadOnly(true)` — there's just no pure-JPA equivalent.
- JPA doesn't define an exception specifically for `UNIQUE` constraint violations. The closest thing is `EntityExistsException`, but that only fires when primary keys collide. `PersistenceException` exists too, but it's too generic to act on safely. Hibernate's own `ConstraintViolationException` is the only thing that actually distinguishes a `UNIQUE` violation, so that's the one place I had to reach past the spec.

---

## Why Is There a Dedicated "Broken" Persistence Unit?

-> In unit tests, simulating an infrastructure failure is easy — I just mock the repository to throw whatever exception I want. Integration tests are a different story: they run against a real (if in-memory) persistence stack, so there's no mock sitting there to misbehave on command.

To still verify that `ServiceException` gets thrown correctly when something goes wrong at the infrastructure level, I added a second, deliberately broken H2 persistence unit — one missing a valid Hibernate dialect property. Pointing a test at that persistence unit reliably blows up the way a real infrastructure failure would, which lets me confirm the service layer actually catches it and translates it into a `ServiceException`, instead of leaking a raw Hibernate exception upward.

---

## Why Rich Domain Model Over Anemic Domain Model?

-> While applying the layered architecture and writing the update/add methods for the `Patient` and `Appointment` entities, I noticed I was repeating the same validation rules in more than one place. I figured I was doing something wrong — I'd just learned about the DRY (Don't Repeat Yourself) principle — so I asked an AI model about it. That was the first time I ran into the terms *Rich Domain Model* and *Anemic Domain Model*. The AI's answer wasn't quite enough, so I went digging on my own and found Martin Fowler's and Eric Evans's writing on the topic. [A short article by Martin Fowler](https://martinfowler.com/bliki/AnemicDomainModel.html) in particular convinced me to go with a rich domain model.

Just questioning that one bit of repetition led me to apply something as fundamental as encapsulation properly — which anemic models simply don't have. My entities stopped being what Fowler calls "bags of data" and started having actual behavior, protecting their own invariants. If they had public setters instead, any caller could put one into a half-valid state and just trust some other layer to clean it up later. Instead, the entity's own API makes that invalid state hard to even represent in the first place.

---

## Why DTOs Instead of Entities on the Controller Layer?

-> Since entities live inside the persistence context, moving them up into a layer that doesn't manage entity managers or transactions causes real problems. Take `Patient`, which has a lazily-fetched `List<Appointment>`. If I let a `Patient` entity reach the controller layer:

1. The controller could call `patient.getAppointments()` directly, which risks throwing a `LazyInitializationException` the moment the entity manager that loaded it has already closed.
2. Because entities here are rich domain objects, controllers would also be able to call their behavior methods — for example, `patient.modifyPatientFields()`. That method *looks* like it persists the change, but it doesn't; it only mutates the in-memory object. A developer could easily assume the update was saved, when actually nothing reaches the database unless something calls `em.merge(patient)` afterward.
3. `TransactionRunner` closes its `EntityManager` safely with try-with-resources every time. But if someone bypasses it and manages an `EntityManager` manually — and forgets to close it — a stray `patient.getAppointments()` call from a controller could trigger lazy loading on a still-managed entity, and Hibernate would happily fire off N+1 queries to satisfy it.
4. `Admin` carries a sensitive `passwordHash` field. Exposing the entity means exposing that field to any controller that touches it, whether it needs it or not.

Using DTOs with clear, intention-revealing names fixed all of that at once — better readability, and a hard boundary between persistence state and UI state that nothing can accidentally cross.

---

## Why I Haven't Used DTO Projection on the Repository Layer?

-> DTO projection avoids loading an entity in full and cuts down on memory usage. But I deliberately set up my queries to return full entities and did the DTO mapping at the service layer instead, because I wanted *all* the business logic to live in the service layer, for the sake of separation of concerns. To put it more plainly: I wanted the repository layer to stay agnostic of what any particular caller — UI, API, whatever — actually needs from the data, and only know about database interactions and the entity model itself.

Since this is a single-user desktop app that's never going to see serious transaction volume, I decided the performance cost was tolerable. I'm fully aware of the tradeoff: I gave up the chance to fine-tune queries at the projection level, in exchange for keeping the repository layer simple and intention-pure.

---

## Why Logging Happens at the Service Layer?

-> Even though the service layer here is coded specifically for this GUI app, it's written in a way that some other consumer — a future web app, say — could use it too. If logging lived in the controller instead, every single consumer would end up duplicating that responsibility on its own.

That said, controllers still log UI-specific situations where it makes sense — things like log-zip export operations for bug reports, media/sound playback issues, repeated failed login attempts, or scene-switching failures. Those are UI concerns, not business ones, so they stay where they happen.

I also didn't want logging in the repository layer, because a repository only knows that *a query* failed — it has no idea *why* that query was being run in the first place (was it a login? a reminder load? a patient deletion?). The service layer is the only place that has both pieces of context: the technical failure and the business operation it was part of. Logging there means I get the operation name, I can see both domain exceptions (business rule violations) and infrastructure exceptions, and I avoid leaking low-level exception details into a user-facing alert — by the time something reaches a controller, it's already been translated into a clean `ServiceException`.

---

## Why MVC Over MVVM?

-> JavaFX's FXML already pairs each view (`Login.fxml`) with a controller (`LoginController.java`) through `FXMLLoader` and `@FXML` bindings — that's MVC baked into the framework itself. The app also has a clear event-driven flow: buttons, tables, date pickers, pagination controls, and dialogs all just trigger controller methods directly.

MVVM earns its complexity when an app is heavily reactive — lots of controls bound to observable domain state, several views sharing the same presentation model, or a UI that needs to update itself automatically from some long-lived state object. Implant Tracker was never going to have that shape, so adding a ViewModel layer on top would have been ceremony without payoff.

---

## Why Is There Validation on Controllers?

-> Controller-level validation is purely about UX. Text fields with invalid input get styled immediately through listeners, so the user notices the problem as they type, instead of after submitting. But that validation is not a security boundary on its own — I deliberately didn't block the submit button when a field is in an invalid state. If the user submits anyway, the service layer is what actually rejects it, throwing an exception that the controller catches and turns into a user-friendly error alert. The UI hints at problems early; the service layer is what actually enforces the rules.

---

## Why a Custom Alert System?

-> The built-in JavaFX `Alert` uses native OS window decoration — the title bar and close button are whatever the OS gives you. That means it looks different on Windows than on Linux, and neither one matches the rest of the app's look. That's why I built my own custom alert system instead. It let me round the corners (of an alert dialog), apply the app's own fonts, keep UI nodes consistent across every dialog, and add custom sound effects per alert type (`error-alert.mp3`, `approved-alert.mp3`, and so on).

The tradeoff was upfront effort — five separate FXML files and five controller classes instead of one line of `new Alert(...)` — but the payoff is a dialog system that actually looks like part of the same app, on every OS.

---

## Why a Two-Layer Dispose Pattern on Controllers?

-> Before this pattern existed, I was just casually watching the app's RAM and CPU usage in Task Manager. I noticed memory usage kept climbing over time and decided to actually dig into it instead of ignoring it. I took a heap snapshot using IntelliJ's profiler and, while going through the `.hprof` file, found that several controllers — along with all their UI nodes — weren't being garbage collected. The reason was that event handlers and listeners on those nodes were holding strong references right back to their controller.

So I leaned on the inheritance relationship already shared by every controller to fix it properly: `BaseController` cleans up title-bar handlers, and each `InteractiveController` subclass cleans up its own listeners, both triggered automatically every time `switchScene()` runs.

---

## Why Are There Exception Filters on `FatalExceptionHandler.java`?

-> Some MaterialFX UI nodes — `MFXComboBox` in particular — throw harmless, meaningless exceptions during completely normal user interaction. They're bugs in the library, not real problems. Without a filter, `FatalExceptionHandler`'s global `UncaughtExceptionHandler` would treat them like any other crash and take the whole app down over nothing.

The filter checks where an error started, not its message: the first MaterialFX or app class in the stack trace has to be a MaterialFX one. The message can't tell them apart, because my own code can cause the same one, and the index in it changes with the content of the control. Ignored errors are logged as a warning, so an unknown one still leaves a trace.

---

## Why I Haven't Tested the Controller Layer?

-> As far as I understand TDD (Test-Driven Development), the point of writing tests is to automate checking the rules and decisions that *aren't* expected to change — you could think of it as pouring concrete around a fixed decision. For business logic that comes from customer requirements or industry standards, that's exactly what you want: when that logic changes later, the tests immediately tell you whether expected behavior broke.

The controller layer of a GUI app is the opposite kind of decision. What I decide there can change purely because a consumer asked for something different, or because I changed my own mind — a screen using a list might become a table, or a button's whole behavior might shift just because I swapped UI libraries (I actually went through this moving from JFoenix's `JFXButton` to MaterialFX's `MFXButton`). Pouring concrete around decisions that volatile doesn't protect anything — it just makes every UI tweak break a test that was never really about a "rule" in the first place.

The other reason is more practical: this project's whole focus was learning backend-adjacent concepts. Despite how much effort went into the UI and UX, testing the controller layer would have cost real time without teaching me anything new. That said, I didn't skip testing the UI altogether — I just did it manually, functionally, throughout development instead of automating it.

---

## Why Does `Launcher.java` Exist?

-> The JVM has a special check for any main class that extends `javafx.application.Application` directly: it verifies the JavaFX runtime is available *before* that runtime has actually been initialized. That check works fine when JavaFX is loaded properly from the module path, but falls apart once the app is packaged as a shaded (fat) JAR, where everything — JavaFX included — ends up bundled on the plain classpath instead. In that setup, extending `Application` directly makes the JVM throw an error right at launch, before JavaFX even gets a chance to start.

`Launcher` exists purely to dodge that check: it's a plain class with no JavaFX inheritance at all, so the JVM starts it with zero restrictions, and *then* `Application.launch()` boots the JavaFX runtime and hands off to `ImplantTrackerApp`. It's a small, slightly annoying class, but it's the standard workaround for this exact JavaFX + shaded-JAR problem.

---

## Why I Didn't Package the App Using jlink's Custom JRE?

-> I tried jlink both through the Maven jlink plugin and directly as the JDK 21 command-line tool. The problem was that some dependencies — Flyway and the MySQL Connector/J among them — are non-modular: they have no `module-info.java`, and rely on the classpath instead of Java 9's module path. jlink needs a fully resolved module graph to build a custom runtime, and non-modular dependencies broke that resolution, so I kept hitting errors trying to build a trimmed-down JRE.

Instead, I let `jpackage` handle it: it bundles a full JRE image alongside the shaded JAR, rather than a custom-trimmed one. It's a slightly bigger installer than a perfectly trimmed runtime would be, but it actually works, which trimmed-and-broken does not.

---
