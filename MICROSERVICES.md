# Spring Cloud Microservices — Library System

A step-by-step guide to understanding every part of this project.

---

## Spring Boot vs Spring Cloud — What Is the Difference?

Before reading the rest of this guide, it is important to understand that
**Spring Boot** and **Spring Cloud** are two different things that work together.

---

### Spring Boot — Build One Service

Spring Boot's job is to make it easy to build and run **a single application**.
It handles:

- Auto-configuration (no XML)
- Embedded server (Tomcat runs inside your JAR)
- Opinionated defaults so you write less boilerplate

```
  You write business logic
         │
         ▼
  ┌─────────────────────────┐
  │      Spring Boot        │
  │                         │
  │  • Embedded Tomcat      │
  │  • Auto-configuration   │
  │  • Starter dependencies │
  └─────────────────────────┘
         │
         ▼
  Runs as a standalone JAR
  java -jar member-service.jar
```

> Think of Spring Boot as the tool that builds **one brick**.

---

### Spring Cloud — Connect Many Services

Spring Cloud's job is to solve the problems that appear **when you have many
Spring Boot services running at the same time**:

- How does service A find service B's address?
- How do we balance load across multiple instances?
- How do we call another service without writing HTTP boilerplate?

```
  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
  │ Spring Boot  │    │ Spring Boot  │    │ Spring Boot  │
  │   Service A  │    │   Service B  │    │   Service C  │
  └──────┬───────┘    └──────┬───────┘    └──────┬───────┘
         │                   │                   │
         └───────────────────┼───────────────────┘
                             │
                    Spring Cloud handles:
                             │
               ┌─────────────▼──────────────┐
               │  • Service Discovery        │  ← Eureka
               │  • Declarative HTTP Client  │  ← OpenFeign
               │  • Load Balancing           │  ← Spring Cloud LoadBalancer
               │  • Config Management        │  ← Spring Cloud Config
               │  • API Gateway              │  ← Spring Cloud Gateway
               └────────────────────────────┘
```

> Think of Spring Cloud as the **infrastructure glue** that connects all the bricks.

---

### Side-by-Side Comparison

```
┌─────────────────────┬──────────────────────────────┬───────────────────────────────┐
│                     │        Spring Boot            │        Spring Cloud           │
├─────────────────────┼──────────────────────────────┼───────────────────────────────┤
│ Purpose             │ Build a single service        │ Coordinate many services      │
│ Scope               │ One JAR / one process         │ The whole distributed system  │
│ What it gives you   │ Web server, REST, DB access   │ Discovery, routing, Feign     │
│ Works alone?        │ YES — runs without the cloud  │ NO — needs Spring Boot apps   │
│ Key annotation      │ @SpringBootApplication        │ @EnableEurekaServer           │
│                     │                               │ @EnableFeignClients           │
│ Config file         │ application.yml (app config)  │ eureka.client.serviceUrl      │
│ Example in project  │ BookServiceApplication.java   │ MemberClient.java (Feign)     │
│                     │ runs on port 8082             │ discovers member-service      │
└─────────────────────┴──────────────────────────────┴───────────────────────────────┘
```

---

### How They Layer in This Project

```
YOUR CODE (controllers, models, business logic)
        │
        ▼
┌───────────────────────────────────────────────────────────┐
│                      Spring Boot                          │
│   Starts the app  •  Serves HTTP  •  Wires beans          │
└───────────────────────────────┬───────────────────────────┘
                                │  Spring Boot alone is enough
                                │  for a single service.
                                │
                                │  Add Spring Cloud when you need
                                │  services to talk to each other.
                                ▼
┌───────────────────────────────────────────────────────────┐
│                      Spring Cloud                         │
│                                                           │
│  eureka-server   → registry of who is running where       │
│  eureka-client   → auto-registers this service on start   │
│  OpenFeign       → call another service by name, not IP   │
│  Load Balancer   → pick one instance when many are alive  │
└───────────────────────────────────────────────────────────┘
                                │
                                ▼
          Services find each other without hardcoded URLs
```

---

### Concrete Example from This Project

| Situation | Spring Boot handles it | Spring Cloud handles it |
|---|---|---|
| `BookController` responds to `GET /books` | YES — it's just a `@RestController` | not involved |
| `loan-service` starts up and announces itself | Spring Boot starts the process | Eureka client registers it |
| `loan-service` calls `member-service` | not involved | Feign + Eureka resolve the address |
| Two instances of `book-service` are running | not involved | Load Balancer picks one per request |

---

## Project Structure

Each service follows a **clean layered architecture**. Every layer has one job
and depends only on the layer directly below it.

```
SpringMicro/                          ← Maven parent (multi-module)
├── pom.xml
│
├── eureka-server/                    ← Service Registry (port 8761)
│   └── EurekaServerApplication.java
│
├── member-service/                   ← Library Member Service (port 8081)
│   └── src/main/java/
│       └── com/example/memberservice/
│           ├── MemberServiceApplication.java
│           ├── controller/
│           │   └── MemberController.java   ← HTTP in/out only
│           ├── service/
│           │   ├── MemberService.java      ← interface (contract)
│           │   └── MemberServiceImpl.java  ← business logic
│           ├── repository/
│           │   └── MemberRepository.java   ← in-memory data store
│           └── model/
│               └── Member.java             ← pure domain object
│
├── book-service/                     ← Book Catalog Service (port 8082)
│   └── src/main/java/
│       └── com/example/bookservice/
│           ├── BookServiceApplication.java
│           ├── controller/
│           │   └── BookController.java
│           ├── service/
│           │   ├── BookService.java
│           │   └── BookServiceImpl.java
│           ├── repository/
│           │   └── BookRepository.java
│           └── model/
│               └── Book.java
│
└── loan-service/                     ← Loan Orchestrator (port 8083)
    └── src/main/java/
        └── com/example/loanservice/
            ├── LoanServiceApplication.java
            ├── controller/
            │   └── LoanController.java
            ├── service/
            │   ├── LoanService.java
            │   └── LoanServiceImpl.java    ← calls Feign clients
            ├── repository/
            │   └── LoanRepository.java
            ├── model/
            │   └── Loan.java
            ├── client/                     ← Feign (inter-service HTTP)
            │   ├── MemberClient.java
            │   └── BookClient.java
            └── dto/                        ← local copies of remote models
                ├── MemberDto.java
                └── BookDto.java
```

---

## Clean Architecture — Why These Layers?

```
  HTTP Request
       │
       ▼
┌──────────────────────────────────────────────────┐
│  Controller                                      │
│  • Receives HTTP request                         │
│  • Validates input format                        │
│  • Calls service                                 │
│  • Maps result to HTTP response (200 / 400 / 404)│
│  • Knows NOTHING about data storage              │
└────────────────────┬─────────────────────────────┘
                     │ calls
                     ▼
┌──────────────────────────────────────────────────┐
│  Service (interface + impl)                      │
│  • Contains ALL business rules                   │
│  • e.g. "a book must be available to be borrowed"│
│  • Calls repository for data                     │
│  • Knows NOTHING about HTTP                      │
└────────────────────┬─────────────────────────────┘
                     │ calls
                     ▼
┌──────────────────────────────────────────────────┐
│  Repository                                      │
│  • Owns the data store (in-memory List here)     │
│  • Provides findAll / findById / save            │
│  • Knows NOTHING about business rules or HTTP    │
└────────────────────┬─────────────────────────────┘
                     │ uses
                     ▼
┌──────────────────────────────────────────────────┐
│  Model                                           │
│  • Plain Java class                              │
│  • No Spring annotations                         │
│  • Represents one real-world concept             │
└──────────────────────────────────────────────────┘
```

### Why use a Service interface?

```java
// LoanController depends on the interface, not the implementation
private final LoanService loanService;       // ← interface

// Spring injects the real implementation at startup
// In tests you can inject a fake without changing the controller
```

The controller never imports `LoanServiceImpl`.
If the business logic changes, only the `Impl` file changes — the controller is untouched.

### loan-service — extra layers for inter-service calls

```
  LoanController
       │ calls
       ▼
  LoanServiceImpl
       ├── calls MemberClient (Feign) ──► member-service over HTTP
       ├── calls BookClient   (Feign) ──► book-service   over HTTP
       └── calls LoanRepository       ──► local in-memory store
```

The controller knows nothing about Feign.
The service knows nothing about HTTP routing.
Each layer has exactly one responsibility.

### Why DTOs in loan-service?

`loan-service` defines its own `MemberDto` and `BookDto` instead of importing
the model classes from other services. This is **intentional**:

```
  member-service           loan-service
  ┌──────────────┐         ┌──────────────────────┐
  │ Member       │  HTTP   │ MemberDto            │
  │  id          │ ──────► │  id                  │
  │  name        │  JSON   │  name                │
  │  email       │         │  email               │
  │  phone       │         │  (phone not needed)  │
  └──────────────┘         └──────────────────────┘
```

If `member-service` adds a new field, `loan-service` is not affected.
Services are **loosely coupled** — they share a JSON contract, not Java code.

---

## Step 1 — What Problem Are We Solving?

In a traditional monolith, all features live inside one deployable JAR.
In a **microservices** architecture each feature is its own independent service.

**The challenge:** service A needs to call service B — but B's address can change any time
(scaling, redeployment, containerization). We cannot hardcode IPs.

**The solution:** a **Service Registry**. Every service announces itself ("I'm alive at this address")
and any other service can look it up by name.

---

## Step 2 — Eureka Server (the Registry)

**Location:** `eureka-server/`

### What it does
Netflix Eureka acts as a phone book for your services.
- Services **register** themselves on startup.
- Services **heartbeat** every 30 seconds to prove they are alive.
- Services **look up** other services by their `spring.application.name`.

### Key annotation

```java
@EnableEurekaServer   // Turns this Spring Boot app into a Eureka registry
```

### Key configuration (`application.yml`)

```yaml
eureka:
  client:
    register-with-eureka: false  # The server does NOT register itself
    fetch-registry: false        # The server does NOT fetch registry from elsewhere
```

### Dashboard
After starting, open **http://localhost:8761** to see all registered services.

---

## Step 3 — Member Service (independent service)

**Location:** `member-service/`
**Port:** `8081`

### Layer responsibilities

```
MemberController        receives GET/POST /members, returns HTTP responses
       │
MemberService           interface — defines what operations exist
MemberServiceImpl       implementation — business rules live here
       │
MemberRepository        owns the in-memory List<Member> and ID counter
       │
Member                  plain class: id, name, email, phone
```

### Endpoints

| Method | Endpoint          | Description         |
|--------|-------------------|---------------------|
| GET    | `/members`        | List all members    |
| GET    | `/members/{id}`   | Get member by ID    |
| POST   | `/members`        | Create a new member |

### How it registers with Eureka

Spring Boot auto-configures the Eureka client as soon as you add the dependency.
The only required config is telling it where the server lives:

```yaml
spring:
  application:
    name: member-service        # ← This is the name other services use to find you

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

No `@EnableDiscoveryClient` annotation is needed in Spring Cloud 2022+;
the presence of `spring-cloud-starter-netflix-eureka-client` on the classpath
auto-enables registration.

---

## Step 4 — Book Service (independent service)

**Location:** `book-service/`
**Port:** `8082`

### Layer responsibilities

```
BookController          receives GET/POST/PUT /books, returns HTTP responses
       │
BookService             interface — defines what operations exist
BookServiceImpl         business rules: checks availability before borrowing
       │
BookRepository          owns the in-memory List<Book> and ID counter
       │
Book                    plain class: id, title, author, available (boolean)
```

### Endpoints

| Method | Endpoint              | Description                             |
|--------|-----------------------|-----------------------------------------|
| GET    | `/books`              | List all books                          |
| GET    | `/books/{id}`         | Get book by ID                          |
| POST   | `/books`              | Add a new book                          |
| PUT    | `/books/{id}/borrow`  | Mark a book as borrowed (internal use)  |

The `/borrow` endpoint is designed to be called by `loan-service`, not end users directly.
This is a common pattern: services expose internal endpoints that only other services use.

---

## Step 5 — Loan Service (the Orchestrator)

**Location:** `loan-service/`
**Port:** `8083`

This is where the real microservices magic happens.
`loan-service` **does not know** the address of `member-service` or `book-service`.
It uses **OpenFeign** to call them by name, and **Eureka** resolves the name to a real address.

### Layer responsibilities

```
LoanController          receives POST /loans/borrow, returns HTTP responses
       │                knows nothing about Feign or other services
LoanService             interface
LoanServiceImpl         orchestrates the borrow operation:
       │                  1. calls MemberClient  → validates member
       │                  2. calls BookClient    → validates + marks book
       │                  3. calls LoanRepository → persists the loan
       ├── MemberClient  Feign interface → HTTP calls to member-service
       ├── BookClient    Feign interface → HTTP calls to book-service
       └── LoanRepository  owns the in-memory List<Loan>
```

### OpenFeign — Declarative HTTP Client

Instead of writing `RestTemplate` boilerplate, you declare an interface:

```java
@FeignClient(name = "member-service")   // Eureka service name
public interface MemberClient {

    @GetMapping("/members/{id}")
    MemberDto getMemberById(@PathVariable("id") Long id);
}
```

Spring generates the HTTP client implementation automatically.
At runtime Feign asks Eureka: "What is the address of `member-service`?"
and routes the request there — with **client-side load balancing** built in.

### Enabling Feign

```java
@SpringBootApplication
@EnableFeignClients    // Scans for @FeignClient interfaces and wires them up
public class LoanServiceApplication { ... }
```

### DTOs (Data Transfer Objects)

`loan-service` defines its own `MemberDto` and `BookDto` classes.
These are local copies of the fields it needs — it does NOT import the other services' jars.
This is intentional: services should be **loosely coupled**.

### Borrow Flow

```
POST /loans/borrow?memberId=1&bookId=2
         │
         ▼  LoanController delegates to LoanServiceImpl
         │
         ├─ Feign → GET member-service/members/1    (validate member exists)
         ├─ Feign → GET book-service/books/2        (validate availability)
         ├─ Feign → PUT book-service/books/2/borrow (mark as borrowed)
         └─ LoanRepository.save()  →  returns full Loan record
```

---

## Step 6 — How the Pieces Connect

```
┌─────────────────────────────────────────────────────┐
│                   Eureka Server                      │
│                 localhost:8761                       │
│                                                      │
│  Registry:                                           │
│    member-service → 127.0.0.1:8081                  │
│    book-service   → 127.0.0.1:8082                  │
│    loan-service   → 127.0.0.1:8083                  │
└──────────┬──────────────┬──────────────┬────────────┘
           │ register     │ register     │ register + lookup
           ▼              ▼              ▼
   ┌───────────────┐ ┌───────────┐ ┌────────────────────┐
   │ member-service│ │book-service│ │   loan-service     │
   │   :8081       │ │  :8082    │ │     :8083          │
   │               │ │           │ │  ┌──────────────┐  │
   │ GET /members  │ │ GET /books│ │  │ MemberClient │──┼──► member-service
   │ POST /members │ │ POST ...  │ │  │ BookClient   │──┼──► book-service
   └───────────────┘ │ PUT borrow│ │  └──────────────┘  │
                     └───────────┘ └────────────────────┘
```

---

## Step 7 — How to Run

Start services **in this order** (each in a separate terminal):

```bash
# 1. Start Eureka Server first — services need it to register
cd eureka-server
../mvnw spring-boot:run

# 2. Start independent services (order doesn't matter between these two)
cd member-service
../mvnw spring-boot:run

cd book-service
../mvnw spring-boot:run

# 3. Start the orchestrator last (it calls the other two)
cd loan-service
../mvnw spring-boot:run
```

---

## Step 8 — Try It Out

### Verify Eureka Dashboard
Open http://localhost:8761 — you should see 3 services registered.

### List all members
```
GET http://localhost:8081/members
```

### List all books
```
GET http://localhost:8082/books
```

### Borrow a book (cross-service call)
```
POST http://localhost:8083/loans/borrow?memberId=1&bookId=1
```
This single request triggers 3 inter-service calls behind the scenes.

### Try borrowing an unavailable book
Book ID 3 ("Design Patterns") is seeded as unavailable:
```
POST http://localhost:8083/loans/borrow?memberId=1&bookId=3
```
Expected response: `400 Bad Request` with an explanatory message.

### List all loans
```
GET http://localhost:8083/loans
```

---

## Key Concepts Summary

| Concept                  | What it means in this project                                          |
|--------------------------|------------------------------------------------------------------------|
| **Service Registry**     | Eureka Server holds the address of every running service               |
| **Service Registration** | Each service announces itself to Eureka on startup                     |
| **Service Discovery**    | Feign asks Eureka for an address instead of using a hardcoded URL      |
| **OpenFeign**            | Turns a Java interface into a fully managed HTTP client                |
| **Load Balancing**       | If multiple instances of a service run, Feign distributes requests     |
| **Loose Coupling**       | Services share no code — they communicate only via HTTP contracts      |
| **Orchestration**        | loan-service coordinates multiple services to fulfill one business operation |