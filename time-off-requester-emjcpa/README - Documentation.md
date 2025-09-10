# time-off-requester-emjcpa

## Project Overview

**time-off-requester-emjcpa** is a Spring Boot REST API for managing employee vacation requests and approvals. The system allows employees to submit vacation requests, view their remaining vacation days, and track request statuses. Managers can view all requests, filter by status, see overlapping requests, and approve or reject requests, ensuring enough staff remain to meet end-of-year goals.

## Features

- Employees can:
  - Submit vacation requests (up to 30 days per year)
  - View their requests (filter by status: approved, pending, rejected)
  - Check remaining vacation days

- Managers can:
  - View all vacation requests (filter by status)
  - View requests for individual employees
  - See overlapping vacation requests
  - Approve or reject requests

- Validation and error handling for all business rules
- DTOs and mappers for clean API contracts
- Unit and integration tests for business logic and endpoints

## Technologies Used

- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database (in-memory for testing)
- Lombok (optional)
- Spring Boot Test (JUnit, Mockito)
- (Optional) Swagger/OpenAPI for API documentation

## Setup Instructions

1. **Clone the repository:**
   ```
   git clone https://github.com/yourusername/time-off-requester-emjcpa.git
   cd time-off-requester-emjcpa
   ```

2. **Build the project:**
   ```
   mvn clean install
   ```

3. **Run the application:**
   ```
   mvn spring-boot:run
   ```
   The API will be available at `http://localhost:8080`.

4. **Access H2 Console (for development/testing):**
   - Visit `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:testdb`
   - User: `sa`
   - Password: (leave blank)

5. **(Optional) Access Swagger UI:**
   - Visit `http://localhost:8080/swagger-ui.html` (if Swagger is enabled)

## API Usage

### Employee Endpoints

- **View Requests:**  
  `GET /employees/{id}/requests?status=APPROVED|PENDING|REJECTED`

- **View Remaining Vacation Days:**  
  `GET /employees/{id}/remaining-days`

- **Submit Vacation Request:**  
  `POST /employees/{id}/requests`  
  **Body:**  
  ```json
  {
    "vacationStartDate": "2025-12-20",
    "vacationEndDate": "2025-12-25"
  }
  ```

### Manager Endpoints

- **View All Requests:**  
  `GET /managers/requests?status=APPROVED|PENDING|REJECTED`

- **View Requests for Employee:**  
  `GET /managers/employees/{id}/requests`

- **View Overlapping Requests:**  
  `GET /managers/requests/overlapping?start=2025-12-20&end=2025-12-25`

- **Approve Request:**  
  `POST /managers/requests/{requestId}/approve`  
  **Body:**  
  ```json
  {
    "managerId": 1
  }
  ```

- **Reject Request:**  
  `POST /managers/requests/{requestId}/reject`  
  **Body:**  
  ```json
  {
    "managerId": 1
  }
  ```

### Example Response (Vacation Request)
```json
{
  "id": 123,
  "author": 5,
  "status": "APPROVED",
  "resolved_by": 1,
  "request_created_at": "2025-08-15T12:57:13.506Z",
  "vacation_start_date": "2025-12-20",
  "vacation_end_date": "2025-12-25"
}
```

## How to Run Tests

- **Run all tests:**
  ```
  mvn test
  ```
- Unit tests are located in `src/test/java/com/example/time_off_requester_emjcpa/service/`
- Integration tests are located in `src/test/java/com/example/time_off_requester_emjcpa/controller/`

## Design Decisions & Notes

- **Role-based access:** Manager functionality is determined by the `role` field in the `Employee` entity.
- **DTOs and mappers:** Used to decouple API contracts from internal models.
- **Validation:** All input is validated via annotations and service-layer checks. Errors are handled globally.
- **Testing:** Both unit and integration tests are provided for reliability.
- **In-memory database:** H2 is used for easy setup and testing.
- **Extensibility:** The project is structured for easy extension (e.g., adding authentication, more roles, etc.).

