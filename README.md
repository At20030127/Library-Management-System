Library Management System

Spring Boot + PostgreSQL + Frontend

Complete project guide: topics, features, flows, database and build plan
Library Management System - Project Guide | Page 2

1. Project Overview
A web application to manage a library: books, members, issuing and returning, fines, reservations and
reports. A separate frontend (React, Angular, Vue or Thymeleaf) talks to a Spring Boot REST API backed
by PostgreSQL.

Suggested stack
• Java 17+, Spring Boot 3.x, Maven
• Spring Web, Spring Data JPA, Validation, Security (JWT)
• PostgreSQL 
• Lombok, MapStruct, springdoc-openapi (Swagger)
• JUnit 5 and Mockito for testing
• Frontend: React (recommended) or Thymeleaf; Docker for deployment

Architecture
+--------------+ HTTP/JSON +---------------------------+ +------------+
| Frontend | ------------> | Spring Boot Backend | -----> | PostgreSQL |
| (React etc.) | <------------ | Controller -> Service -> | <----- | database |
| port 3000 | + JWT | Repository | JPA | |
+--------------+ +---------------------------+ +------------+

3. Topics to Learn

Area What to cover
Java prerequisites OOP, collections, generics, streams and lambdas, exception handling, Maven/Gradle
Spring Core IoC and Dependency Injection, beans,
@Component/@Service/@Repository/@Autowired, scopes, @Configuration
Spring Boot basics Auto-configuration, starters, @SpringBootApplication, application.yml, profiles, Spring
Initializr
REST APIs @RestController, @GetMapping/@PostMapping, @PathVariable, @RequestParam,
@RequestBody, ResponseEntity, DTOs, MapStruct
Persistence Spring Data JPA, Hibernate, entities and relationships, JpaRepository, custom
queries, @Transactional, Flyway/Liquibase
Validation and errors @Valid, @NotNull, @Size, @ControllerAdvice, @ExceptionHandler, custom
exceptions
Security Spring Security, JWT, BCrypt, role-based access, CORS and CSRF
Testing JUnit 5, Mockito, @SpringBootTest, @WebMvcTest, @DataJpaTest, Testcontainers
Tooling Swagger/OpenAPI, SLF4J/Logback, Lombok, Actuator
Advanced Caching, @Async, @Scheduled, email, file upload, Kafka/RabbitMQ (optional)
Deployment Docker, Docker Compose, GitHub Actions, cloud hosting
Frontend (React) JavaScript ES6, components, props, state, hooks, React Router, Axios with JWT
interceptor, forms, protected routes, UI library (MUI/Tailwind/Bootstrap)

5. Features and Data Model
   
Library Management System - Project Guide | Page 3
Core features
• Add, update, delete and search books
• Manage members (active / blocked)
• Issue and return books, track due dates
• Fine calculation for overdue books
Advanced features
• Login with roles: Admin, Librarian, Member
• Reservations for unavailable books
• Overdue reports and email reminders
• Search, filter and pagination (title, author, category, ISBN)
Entities
Entity Main fields
Book id, title, isbn, category, authors, totalCopies, availableCopies
Author / Category id, name (Book has many-to-many with Author, many-to-one with Category)
Member id, name, email, phone, membershipDate, status
BorrowRecord id, member, book, issueDate, dueDate, returnDate, status
Fine id, borrowRecord, amount (BigDecimal), paid
Reservation id, member, book, reservedDate, status
User id, username, password (BCrypt), role (table name: users)
Relationships
Category 1---* Book *---* Author
Member 1---* BorrowRecord *---1 Book
BorrowRecord 1---0..1 Fine
Member 1---* Reservation *---1 Book
User 1---1 Member (login account linked to member profile)
Package structure
com.example.library
|-- controller
|-- service
|-- repository
|-- entity
|-- dto
|-- exception
|-- config
|-- security
Library Management System - Project Guide | Page 4

7. Project Flow

4.1 Backend request flow (every API call)
Request
-> CORS filter
-> JWT filter (validate token, load user and role)
-> Controller (validate input with @Valid, map to DTO)
-> Service (business rules, @Transactional)
-> Repository (JPA query)
-> PostgreSQL
-> back up the chain: Entity -> DTO -> JSON response
(any error -> @ControllerAdvice -> standard JSON error)
4.2 Registration and login
Register page -> POST /api/auth/register -> BCrypt hash -> save User (role = MEMBER)
Login page -> POST /api/auth/login -> check credentials -> return JWT
Frontend -> stores token, sends "Authorization: Bearer <token>" on every request
Frontend -> reads role -> shows Admin / Librarian / Member menu
4.3 Manage books (Admin / Librarian)
Books page -> GET /api/books?title=&page=0&size=10 (search + pagination)
Add book -> POST /api/books
Edit book -> PUT /api/books/{id}
Delete -> DELETE /api/books/{id} (blocked if copies are currently issued)
4.4 Manage members (Librarian)
Members page -> GET /api/members
Add member -> POST /api/members (status = ACTIVE)
Block/Unblock -> PUT /api/members/{id}/status
4.5 Issue a book (core flow)
Librarian selects member + book -> POST /api/borrow
|
|- Member exists and is ACTIVE? no -> error
|- Member under borrow limit (e.g. 3 books)? no -> error
|- Member has unpaid fines? yes -> error
|- Book availableCopies > 0? no -> offer reservation
|
'- all checks pass:
create BorrowRecord (issueDate = today, dueDate = today + 14 days, status = ISSUED)
book.availableCopies - 1
(all inside one @Transactional)
4.6 Return a book
PUT /api/borrow/{id}/return
|- returnDate = today, status = RETURNED
|- book.availableCopies + 1
|- returnDate > dueDate?
| yes -> fine = overdueDays x ratePerDay -> create Fine (paid = false)
'- if someone reserved this book -> notify next member in queue
4.7 Fine payment
Member "My Fines" -> GET /api/fines/my
Librarian marks paid -> PUT /api/fines/{id}/pay (paid = true)
4.8 Member self-service
Login -> My Dashboard
|- GET /api/borrow/my (current and past books, due dates)
Library Management System - Project Guide | Page 5
|- GET /api/fines/my
|- GET /api/books (browse / search)
'- POST /api/reservations (reserve an unavailable book)
4.9 Background job
@Scheduled (every night at 12 AM)
-> find BorrowRecords where dueDate < today and status = ISSUED
-> mark OVERDUE
-> send reminder email to member

8. Role Access Summary

Action Admin Librarian Member
Manage users / roles Yes No No
Add / edit / delete books Yes Yes No
Manage members Yes Yes No
Issue / return books Yes Yes No
View reports / dashboard Yes Yes No
Browse books Yes Yes Yes
View own history and fines Yes Yes Yes
Reserve a book No No Yes

9. Status Lifecycles

BorrowRecord: ISSUED --> RETURNED
'--> OVERDUE --> RETURNED (fine created)
Fine: UNPAID --> PAID
Member: ACTIVE <--> BLOCKED
Reservation: PENDING --> NOTIFIED --> FULFILLED / EXPIRED

10. Sample API Endpoints

Method Endpoint Purpose
POST /api/auth/register Register a user
POST /api/auth/login Login and get JWT
POST /api/books Add a book
GET /api/books?title=&page;=0 Search books (paginated)
PUT /api/books/{id} Update a book
DELETE /api/books/{id} Delete a book
POST /api/members Register a member
POST /api/borrow Issue a book
PUT /api/borrow/{id}/return Return a book
GET /api/borrow/overdue List overdue books
Library Management System - Project Guide | Page 6
Method Endpoint Purpose
GET /api/fines/my Member's fines
PUT /api/fines/{id}/pay Mark fine as paid
POST /api/reservations Reserve a book
Library Management System - Project Guide | Page 7

11. Frontend Pages and Navigation

Page Who can access
Login / Register Everyone
Dashboard (books, members, overdue counts) Admin, Librarian
Books list with search, filter, pagination Everyone
Add / Edit book Admin, Librarian
Members list and profile Admin, Librarian
Issue / Return book Librarian
My borrowed books and fines Member
Overdue report Admin, Librarian
Login --> role check
|- Admin/Librarian --> Dashboard --+- Books (list -> add/edit)
| |- Members (list -> profile)
| |- Issue / Return
| '- Overdue Report
'- Member --> My Dashboard --------+- Browse Books -> Reserve
|- My Borrowed Books
'- My Fines
Backend items the frontend depends on
• CORS config allowing the frontend origin (e.g. localhost:3000)
• JWT sent in the Authorization: Bearer header
• Consistent JSON error format, e.g. { "status": 404, "message": "Book not found" }
• Paginated responses with page, size, totalElements, totalPages
• DTOs only: never expose entities directly
• Swagger/OpenAPI for testing endpoints

12. PostgreSQL Setup

Dependency (pom.xml)
<dependency>
<groupId>org.postgresql</groupId>
<artifactId>postgresql</artifactId>
<scope>runtime</scope>
</dependency>
Create the database
CREATE DATABASE library_db;
application.yml
spring:
datasource:
url: jdbc:postgresql://localhost:5432/library_db
username: postgres
password: yourpassword
driver-class-name: org.postgresql.Driver
jpa:
hibernate:
Library Management System - Project Guide | Page 8
ddl-auto: update
show-sql: true
properties:
hibernate:
format_sql: true
server:
port: 8080
Use ddl-auto: update while learning, then switch to Flyway migrations before deployment.
PostgreSQL-specific notes
• Reserved word: do not name a table user; use @Table(name = "users").
• IDs: @GeneratedValue(strategy = GenerationType.IDENTITY) works fine.
• Naming: availableCopies maps to available_copies automatically.
• Search: findByTitleContainingIgnoreCase(String title, Pageable pageable) for case-insensitive search.
• Enums: use @Enumerated(EnumType.STRING) so statuses are readable in the DB.
• Money: use BigDecimal for fine amounts, never double.
• Dialect is auto-detected by Hibernate 6 (Spring Boot 3).
Optional: PostgreSQL with Docker
services:
postgres:
image: postgres:16
container_name: library-db
environment:
POSTGRES_DB: library_db
POSTGRES_USER: postgres
POSTGRES_PASSWORD: yourpassword
ports:
- "5432:5432"
volumes:
- pgdata:/var/lib/postgresql/data
volumes:
pgdata:
Start with docker compose up -d.
Common connection errors
Error Cause
password authentication failed Wrong username or password in application.yml
Connection refused PostgreSQL not running or wrong port
database "library_db" does not exist Database not created yet
Library Management System - Project Guide | Page 9

13. Development Plan

Phase Work
1. Backend core Setup, Book CRUD, Member CRUD, validation and exception handling
2. Business logic Issue/Return, fine calculation, pagination/search, reservations
3. Security User + roles, JWT login, role-based endpoint protection, CORS
4. Frontend Project setup, login, protected routes, Books, Members, Issue/Return, dashboards
5. Polish Swagger docs, unit/integration tests, scheduled jobs and emails
6. Deployment Dockerfiles for backend and frontend, docker-compose with DB, deploy
First week
Day Task
Day 1 Spring Initializr (Maven, Java 17, Boot 3.x) with Web, JPA, Validation, PostgreSQL, Lombok;
create DB; configure application.yml; run once
Days 2-3 Category, Author, Book entities; repositories, services, controllers; full CRUD tested in
Postman
Day 4 Member module with the same layers
Day 5 Validation annotations, @ControllerAdvice, standard JSON error format
Tips
• Finish and test one module completely before starting the next.
• Commit to Git after every working feature.
• Test the whole backend in Swagger or Postman before building the frontend.
• Keep a README with the endpoint list and flow diagrams for your portfolio.
