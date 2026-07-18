# 🚀 Time-Off Leave Management System

A production-ready **Java 17 & Spring Boot REST API** built to automate employee vacation management, enforce corporate leave policies, and streamline managerial workflows.

The application balances employee self-service with strict operational continuity controls by enforcing business rules such as annual leave limits, approval workflows, and overlapping vacation detection.

---

# 📖 Table of Contents

- [Features](#-features)
- [Technology Stack](#-technology-stack)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [REST API](#-rest-api)
  - [Employee Endpoints](#employee-endpoints)
  - [Manager Endpoints](#manager-endpoints)
- [Example Request](#example-request)
- [Example Response](#example-response)
- [Getting Started](#-getting-started)
- [Testing](#-testing)

---

# ✨ Features

## 👤 Employee Features

- Submit vacation requests
- Automatic validation against the **30-day annual leave limit**
- View remaining leave balance
- Retrieve leave request history
- Filter requests by status:
  - Pending
  - Approved
  - Rejected

---

## 💼 Manager Features

- View all vacation requests
- Review requests for a specific employee
- Approve leave requests
- Reject leave requests
- Detect overlapping vacation periods between employees

---

# 🛠 Technology Stack

## Backend

- Java 17
- Spring Boot 3
- Spring Web

## Database

- Spring Data JPA
- Hibernate ORM
- H2 In-Memory Database

## Testing

- JUnit 5
- Mockito

## Validation

- Jakarta Bean Validation

## Utilities

- Lombok

---

# 🏗 Architecture

The application follows a **layered architecture** to separate concerns between the API, business logic, and persistence layer.

```
Controller
        │
        ▼
Service Layer
        │
        ▼
Repository Layer
        │
        ▼
Database (H2)
```

---

## Components

### Controllers

Responsible for exposing REST endpoints.

- EmployeeController
- ManagerController

---

### Service Layer

Contains all business logic.

- EmployeeServiceImpl
- VacationRequestServiceImpl

Responsibilities include:

- Leave balance calculation
- Date validation
- Leave policy enforcement
- Manager approval logic

---

### Repository Layer

Handles database operations using Spring Data JPA.

- EmployeeRepository
- VacationRequestRepository

---

### DTO Layer

Uses Data Transfer Objects to prevent exposing internal entities.

---

### Global Exception Handling

A centralized

```
@ControllerAdvice
```

captures application exceptions and returns standardized REST responses.

---

# 📁 Project Structure

```text
src
└── main
    └── java
        └── com.example.time_off_requester_emjcpa
            ├── controller
            │   ├── EmployeeController.java
            │   └── ManagerController.java
            │
            ├── service
            │   ├── EmployeeServiceImpl.java
            │   └── VacationRequestServiceImpl.java
            │
            ├── repository
            │   ├── EmployeeRepository.java
            │   └── VacationRequestRepository.java
            │
            ├── model
            │   ├── Employee.java
            │   ├── VacationRequest.java
            │   └── VacationRequestStatus.java
            │
            ├── dto
            │
            └── exception
                └── GlobalExceptionHandler.java
```

---

# 🌐 REST API

## Employee Endpoints

| Method | Endpoint | Description |
|---------|----------|-------------|
| GET | `/employees/{id}/requests` | Retrieve leave history |
| GET | `/employees/{id}/requests?status=PENDING` | Filter leave history |
| GET | `/employees/{id}/remaining-days` | View remaining leave balance |
| POST | `/employees/{id}/requests` | Submit a vacation request |

---

## Manager Endpoints

| Method | Endpoint | Description |
|---------|----------|-------------|
| GET | `/managers/requests` | View all vacation requests |
| GET | `/managers/requests?status=PENDING` | Filter requests by status |
| GET | `/managers/employees/{id}/requests` | View an employee's requests |
| GET | `/managers/requests/overlapping` | Detect overlapping vacation dates |
| POST | `/managers/requests/{requestId}/approve` | Approve a request |
| POST | `/managers/requests/{requestId}/reject` | Reject a request |

---

# Example Request

**POST**

```
/employees/{id}/requests
```

```json
{
  "vacationStartDate": "2026-12-20",
  "vacationEndDate": "2026-12-25"
}
```

---

# Example Response

```json
{
  "id": 123,
  "author": 5,
  "status": "APPROVED",
  "resolved_by": 1,
  "request_created_at": "2026-07-18T12:57:13.506Z",
  "vacation_start_date": "2026-12-20",
  "vacation_end_date": "2026-12-25"
}
```

---

# 🚀 Getting Started

## Prerequisites

- Java 17+
- Maven 3.6+

---

## Clone the Repository

```bash
git clone https://github.com/JanickVision27/time-off-requester-emjcpa.git

cd time-off-requester-emjcpa
```

---

## Build the Project

```bash
mvn clean install
```

---

## Run the Application

```bash
mvn spring-boot:run
```

The application will start on:

```
http://localhost:8080
```

---

# 💾 H2 Database Console

After running the application, access the database at:

```
http://localhost:8080/h2-console
```

### Connection Settings

| Property | Value |
|----------|-------|
| JDBC URL | `jdbc:h2:mem:testdb` |
| Username | `sa` |
| Password | *(leave blank)* |

---

# 🧪 Testing

The project includes both **unit tests** and **integration tests**.

## Unit Tests

- EmployeeServiceImplTest
- VacationRequestServiceImplTest

Business rules tested include:

- Leave balance calculation
- Date validation
- Leave policy enforcement
- Approval logic

---

## Integration Tests

Integration tests verify:

- REST endpoint availability
- JSON serialization
- HTTP status codes
- Exception handling
- Request validation

---

## Run Tests

```bash
mvn test
```

---

# 📌 Project Highlights

- RESTful API built with Spring Boot
- Layered architecture
- DTO pattern
- Repository pattern
- Global exception handling
- Validation using Jakarta Bean Validation
- Business rule enforcement
- Employee and manager workflows
- H2 in-memory database
- Unit & integration testing with JUnit and Mockito
- Production-ready code structure
