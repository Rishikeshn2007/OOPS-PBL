# Campusly OOP guide

## Explain the project in your viva
Campusly manages students, faculty, courses, resources, activities and bookings. React collects input and displays records. Spring Boot maps HTTP requests to Java controller methods. CampusService applies business rules. JdbcRepository executes parameterized SQL through JdbcTemplate, and SQLite persists records. The same service powers the Java console menu.

## Classes and objects
A class is a definition; an object is one instance in memory. `Student` describes the fields and behavior of every student. Jackson creates a Student object when it deserializes POST /api/students. Spring constructs one CampusController and CampusService bean by default; constructor injection connects them. When a repository reads a row, `mapper.convertValue` constructs an entity object. The database row persists after those Java objects are garbage collected.

```java
Student student = new Student("example-id");
student.setName("Rishikesh N");
student.setUsn("YOUR-USN");
System.out.println(student.summary());
```
This creates an object for explanation; it does not insert a row. API-created IDs are assigned by the service.

## Inheritance and dynamic dispatch
```
BaseEntity
  Person (abstract) -> Student, Faculty
  Resource -> Classroom, Laboratory, Equipment
  Course
  Activity
  Booking
```
BaseEntity owns identity and declares abstract `summary()`. Person shares name, email, department and status. Student adds USN and year; Faculty adds designation. This avoids duplicating common person fields. Java allows multilevel inheritance here: Student extends Person extends BaseEntity.

The resource repository chooses Classroom, Laboratory or Equipment from the stored type. Other room types use Resource. `BaseEntity entity = service.get("resources", id); entity.summary();` calls the actual subclass implementation at runtime. The CLI uses this exact dispatch when listing entities. Do not describe React functions as Java classes.

## Encapsulation and constructors
Entity fields are private. Public getters and setters expose properties to Jackson and JDBC mapping; service validation controls what may be persisted. Setters alone do not enforce every business rule. No-argument constructors support mapping; ID constructors call `super(id)` and show constructor chaining. BaseEntity and Person are abstract, so instantiate their concrete subclasses.

## Interfaces and abstraction
`CrudRepository<T extends BaseEntity>` specifies findAll, findById, save and delete without prescribing storage. `JdbcRepository<T>` implements that contract using SQLite JDBC. `Bookable` declares canBook; Resource implements it. CampusService checks availability through a Bookable reference. A future storage implementation could implement CrudRepository, but repository wiring would need to change; this is not automatic configuration.

## Generics collections lambdas and Streams
JdbcRepository<Student> is a type-safe repository for students. The upper bound requires every stored value to extend BaseEntity. CampusService stores repositories in a LinkedHashMap and returns List results; Optional represents a possibly missing record. Registration centralizes one repository per module. The small unchecked cast in persist is safe only because module registration and the type switch agree; keep them together when extending the project.

`Predicate<BaseEntity>` is a functional interface used by list. The lambda checks searchable JSON text. `stream().filter(matches).toList()` searches records, and `anyMatch` detects overlapping bookings. This is an educational in-memory search over JDBC results, not a database index search. Booking lookup has a SQL index for trigger checks.

## Booking synchronization and transactions
CampusService.save is synchronized. One thread at a time enters validation and persistence on the singleton service. TransactionTemplate commits before the synchronized method returns; an exception rolls back. The overlap condition is `new.start < existing.end && new.end > existing.start`, for the same resource and date. Equal end/start boundaries are permitted.

A Java monitor covers one application instance only. SQLite BEFORE INSERT and BEFORE UPDATE triggers independently reject overlapping intervals and unavailable resources. Foreign keys reject invalid resource/faculty references and protect records in use. SQLite serializes writes; busy_timeout waits up to 10 seconds. This design favors an understandable, small academic system, not high write throughput.

## Multithreading and file handling
Spring's web server runs requests on worker threads. ExportService also owns a single-thread ExecutorService. Its submitted Callable writes a coherent snapshot to a temporary JSON file, reads bytes, and deletes the file in finally. Future.get waits for completion, and @PreDestroy shuts down the executor. This makes background execution and file handling visible, but the HTTP request still waits for the export; it is not a persistent job queue. The integration test explicitly starts eight threads together to request the same slot and asserts exactly one succeeds.

## Exceptions
CampusException extends RuntimeException and carries an HTTP status. ApiExceptionHandler translates validation failures to 400, missing records to 404, and database conflicts to 409. Malformed JSON is rejected. The React form awaits the server and stays open on failure. SQL uses bound placeholders for values; table names are selected from a fixed module registry.

## Packages and responsibilities
| Package | Classes | Purpose |
|---|---|---|
| edu.gmu.campusly | CampuslyApplication | Starts Spring Boot |
| model | BaseEntity, Person, Student, Faculty, Course, Resource, Classroom, Laboratory, Equipment, Activity, Booking, Bookable | Domain state and behavior |
| repository | CrudRepository, JdbcRepository | Generic persistence contract and JDBC implementation |
| service | CampusService, ExportService, DemoDataLoader | Validation, transactions, concurrency, export, initial data |
| controller | CampusController | REST routes and HTTP responses |
| exception | CampusException, ApiExceptionHandler | Business failures and centralized HTTP mapping |
| cli | CampusMenu | Menu-driven Java interface using shared services |

## Important methods
| Class | Methods | Role |
|---|---|---|
| BaseEntity | getId, setId, summary | Common identity and polymorphic contract |
| Person and concrete models | constructors, getters, setters, summary | Entity initialization and state access |
| Resource | canBook | Implements availability contract |
| JdbcRepository | findAll, findById, save, delete, read | SQL CRUD and row-to-object conversion |
| CampusService | list, get, snapshot, save, delete, validate | Business operations, validation and synchronization |
| ExportService | export, close | Threaded JSON file export and cleanup |
| DemoDataLoader | run | Seed once, transactionally, preserving foreign-key IDs |
| CampusController | state, list, get, create, update, delete, export | Maps HTTP to service calls |
| ApiExceptionHandler | campus, database, invalid | Consistent errors |
| CampusMenu | run | Reads console choices, dispatches shared CRUD operations |

See CLASS_METHOD_INDEX.md for every declared Java method, including generated bean accessors and private helpers.

## Walk through one request
1. Students.jsx configures fields for ManagementPage and EntityForm.
2. Form validation checks visible fields. DataContext sends JSON using fetch.
3. CampusController.create receives the module and JSON.
4. CampusService creates a typed Student object, assigns a UUID, validates year, department and email, then uses the repository.
5. JdbcRepository converts bean properties to columns and executes a parameterized insert.
6. SQLite enforces identity/uniqueness constraints. The transaction commits.
7. React reloads the server snapshot; only after success does the form close.

## Viva questions
**Overloading versus overriding?** No-arg and ID constructors are overloaded. Student.summary overrides BaseEntity.summary. Constructors are not inherited or overridden.

**Class versus package?** A class defines an object type; a package groups related classes and provides a namespace.

**Association versus inheritance?** A Course references a faculty ID and a Booking references a resource ID; these are associations. A Student is a Person; that is inheritance.

**Why JDBC instead of JPA?** The assignment specifically requires JDBC. JdbcTemplate manages JDBC connection/statement handling while our repository provides explicit SQL.

**Does synchronized alone protect two servers?** No. The database constraints/triggers protect persistence independently of the Java monitor.

**Are activities automatically bookings?** No. Activities describe events with free-text venues. Create a Booking separately to reserve a resource.

**What is not implemented?** Production authentication/roles, per-student course enrollment, activity attendance, arbitrary-minute booking, CSV import and immutable audit history. Do not claim those features during demonstration.

## Authentication and approval extension

Read AUTH_SETUP.md for configuration and the demonstration sequence. The original inheritance hierarchy remains: BaseEntity -> Person -> Student/Faculty, and BaseEntity -> Resource -> Classroom/Laboratory/Equipment. Bookable remains an interface implemented by resources, and summary()/canBook() still demonstrate polymorphism.

New classes follow the same package boundaries:

| Layer | Classes and responsibility |
| --- | --- |
| Model | ApprovalStatus enum defines PENDING/APPROVED/REJECTED; immutable UserAccount record contains verified identity, role and account decision; ResourceRequest record contains the proposal, owner and review result |
| Repository | AccountRepository persists registrations and decisions; ResourceRequestRepository persists proposals and decisions using parameterized JDBC |
| Service | AuthenticationService verifies identities through an interface and checks the configured admin password; ApprovalService enforces the review rules and delegates booking validation to CampusService |
| Security | IdentityVerifier is the contract; FirebaseIdentityVerifier implements it using Firebase Admin SDK; ApiAccessInterceptor checks every API request; WebAccessConfiguration registers it; AdminPasswordTool generates BCrypt hashes |
| Controller | AuthController maps login/logout/current account requests; ApprovalController maps request submission and admin decisions |

Viva questions and answers:

- **Where is abstraction?** IdentityVerifier specifies verify(token) without exposing Firebase implementation details. Tests substitute controlled identities while production uses FirebaseIdentityVerifier. CrudRepository and Bookable are existing examples.
- **Where is encapsulation?** Dependencies are private final fields injected through constructors. Records provide immutable account/request snapshots. All writes go through repositories and service rules, rather than client-supplied status or role.
- **Where is composition?** ApprovalService has AccountRepository, ResourceRequestRepository, CampusService and ObjectMapper dependencies. A ResourceRequest contains booking proposal data; approval creates a Booking, rather than making every pending proposal a confirmed booking subclass.
- **Why an enum?** ApprovalStatus restricts the workflow to three named states and prevents spelling variations. A request moves only from PENDING to APPROVED or REJECTED.
- **Where is polymorphism?** Resource objects are loaded as Classroom, Laboratory or Equipment while referenced through Resource/Bookable. IdentityVerifier's verify method dispatches to the configured implementation.
- **How is identity different from authorization?** Firebase proves which Google account signed in. Java's stored account decision determines whether that account may access the campus APIs. Knowing a user's Gmail does not make the user an admin.
- **How are repeated approvals prevented?** ApprovalService checks PENDING and ResourceRequestRepository uses a conditional UPDATE. The booking and decision run in one transaction, so a failure rolls both back.
- **Why both Java checks and React route guards?** Route guards provide the correct screens. Java enforces permissions even if someone constructs HTTP requests directly.
- **Why a transaction and a monitor?** CampusService acquires its monitor before opening the transaction, matching existing save lock ordering. SQLite constraints/triggers reject overlaps; the transaction keeps approval and reservation consistent.

The configuration package now includes DotEnvLoader.load(), which parses the root .env and supplies defaults before Spring starts. This keeps file parsing separate from authentication and Firebase verification. AuthenticationService may hash a configured plain password once at startup; it continues comparing login attempts against a BCrypt hash.
