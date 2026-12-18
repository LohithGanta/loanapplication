# Loan Application

## Project overview

Loan Application is a full-stack loan management system built with Java,
Spring Boot, Spring Cloud, and MySQL. It is designed as a set of independent
microservices that handle different parts of the loan process.

The project provides a complete workflow for a borrower and an administrator:

1. A user registers and logs in.
2. The user checks loan eligibility and calculates an EMI.
3. The user submits a loan application.
4. The system calculates financial health, affordability, and loan scenarios.
5. The application is stored for review.
6. An administrator reviews the application and approves or rejects it.
7. The user receives the decision and can track application history.

The system separates user management, loan processing, administration,
financial advisory, routing, and service discovery. This structure makes
each feature easier to develop, test, and maintain independently.

## What this project solves

Loan decisions should not be based only on the requested loan amount. A
borrower may have monthly expenses, existing EMI commitments, savings,
employment stability, and a different financial risk profile.

This project helps by:

- Checking whether the requested loan is affordable
- Calculating EMI and total repayment
- Measuring the borrower's financial health
- Comparing safe, balanced, and risky loan scenarios
- Providing a system recommendation for review
- Saving the financial inputs used for each application
- Keeping borrower history separate from administrator decisions
- Recording an audit trail for admin decisions
- Sending notifications when an application status changes

The system recommendation is an advisory result. It does not replace an
administrator's final decision.

## Technologies used

### Backend

- Java 17
- Spring Boot 3.2.5
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Security
- JSON Web Tokens with JJWT
- Spring Cloud Gateway
- Netflix Eureka
- Maven multi-module project

### Data and persistence

- MySQL
- MySQL Connector/J
- Hibernate schema updates

### Frontend

- Thymeleaf templates
- HTML
- CSS
- JavaScript
- Server-Sent Events for live notifications

### Development and testing

- Maven Wrapper
- JUnit
- Spring Boot Test
- Mockito
- Spring Security test support

## Project architecture

The project contains several Spring Boot modules. Each module has a specific
responsibility.

| Module | Port | Responsibility |
|---|---:|---|
| `UserMicroservice` | 8082 | User registration, login, dashboard, notifications, and loan API proxy |
| `LoanMicroservice` | 8084 | Eligibility, EMI, application processing, history, and decision audit |
| `AdminMicroservice` | 8081 | Admin login, dashboard, user management, and loan review |
| `FinancialAdvisorMicroservice` | 8083 | Financial, budget, investment, and AI-related APIs |
| `ApiGateway` | 8080 | Central entry point for routed requests |
| `ServiceRegistry` | 8761 | Optional Eureka service registry |
| `adminServer` | Not configured | Additional admin server module |

The current local configuration has Eureka client registration disabled.
The API Gateway uses direct local URLs, so Eureka is not required for normal
local development.

## Main features

### User registration and authentication

The user service accepts registration and login requests. Successful login
creates a JWT that contains the user's identity and role information.

The token is used for protected user APIs, including loan submission and
borrower history.

### Loan eligibility

The loan service evaluates:

- Monthly income and expenses
- Existing EMI commitments
- Savings
- Employment stability
- Requested loan amount
- Interest rate
- Loan tenure

It calculates net income, FOIR, savings ratio, emergency fund runway,
financial health score, and eligibility status.

### Loan scenarios

The system compares three affordability scenarios:

- Safe scenario: a lower affordability threshold
- Balanced scenario: a middle affordability threshold
- Risky scenario: a higher affordability threshold

For each scenario, the system calculates the possible loan amount, EMI, and
FOIR.

### Loan application history

A borrower can view submitted applications and their current status. The
borrower is identified from the authenticated JWT, so one user cannot read
another user's loan history through the normal API.

### Admin review

The admin dashboard lists loan applications and allows an administrator to:

- Review borrower information
- Approve an application
- Reject an application
- View the decision audit history

Admin decisions are stored separately from the original application data.

### Notifications

The user service stores notifications and provides:

- Notification retrieval
- Mark-all-as-read support
- Server-Sent Events for live updates

The loan service sends notification events when a decision changes.

### Financial advisor

The Financial Advisor module provides endpoints for financial, budget,
investment, and AI-related features. It uses a separate database and can be
started independently.

## Requirements

Before opening the project in VS Code, make sure the following are installed:

- Java 17 or newer
- Maven, or use the Maven Wrapper included with the project
- MySQL
- VS Code
- The Extension Pack for Java, recommended for Java development

The project uses the Maven Wrapper, so a separate Maven installation is not
required when the wrapper runs successfully.

## Open the project in VS Code

1. Open VS Code.
2. Select **File > Open Folder**.
3. Open the repository folder containing the root `pom.xml`.
4. Open a terminal from **Terminal > New Terminal**.
5. Confirm that the terminal starts in the repository root.

The repository root is the folder that contains:

- `pom.xml`
- `mvnw`
- `mvnw.cmd`
- `README.md`
- The service folders

If the terminal does not start in the repository root, use the `cd` command
to move to the folder where the project was cloned.

## Build the project

Run the build from the repository root.

For Linux or macOS:

```bash
./mvnw clean install -DskipTests
```

For Windows:

```powershell
.\mvnw.cmd clean install -DskipTests
```

The build compiles all Maven modules and creates their target files. Run tests
without `-DskipTests` when you want to execute the test suite.

## Configure MySQL

The application expects these databases:

- `admin_db`
- `user_db`
- `loan_application_db`
- `financial_advisor_db`

Create them in MySQL before starting the services. The local configuration
uses Hibernate `ddl-auto: update`, so tables are created or updated after the
database connection succeeds.

Database credentials should be supplied through environment variables rather
than written in source files.

### Linux or macOS terminal

```bash
export SPRING_DATASOURCE_USERNAME='your-database-user'
export SPRING_DATASOURCE_PASSWORD='your-database-password'
```

### Windows PowerShell

```powershell
$env:SPRING_DATASOURCE_USERNAME = "your-database-user"
$env:SPRING_DATASOURCE_PASSWORD = "your-database-password"
```

Environment variables set in a VS Code terminal apply to services started from
that terminal. If you open a new terminal, set the variables again or configure
them in your operating system.

## Configure authentication

The user service creates JWTs and the loan service validates them. Both
services must use the same JWT secret.

### Linux or macOS terminal

```bash
export JWT_SECRET='your-jwt-secret'
```

### Windows PowerShell

```powershell
$env:JWT_SECRET = "your-jwt-secret"
```

The current local profile contains development-only values. Do not reuse those
values for a deployed environment.

For production, also configure:

- `ADMIN_BOOTSTRAP_EMAIL`
- `ADMIN_BOOTSTRAP_PASSWORD`
- `CORS_ALLOWED_ORIGINS`
- `INTERNAL_NOTIFICATION_SECRET`
- `GEMINI_API_KEY`
- `GEMINI_PROJECT_ID`

Never commit real passwords, API keys, or JWT secrets to the repository.

## Run the services in VS Code

Use separate VS Code terminals for each service. This keeps the logs visible
and allows each service to be stopped independently.

In each terminal, first confirm that the working directory is the repository
root.

### 1. Start the Loan service

Linux or macOS:

```bash
./mvnw spring-boot:run -pl LoanMicroservice
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -pl LoanMicroservice
```

The Loan service runs on port `8084`.

### 2. Start the User service

Linux or macOS:

```bash
./mvnw spring-boot:run -pl UserMicroservice
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -pl UserMicroservice
```

The User service runs on port `8082`.

### 3. Start the Admin service

Linux or macOS:

```bash
./mvnw spring-boot:run -pl AdminMicroservice
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -pl AdminMicroservice
```

The Admin service runs on port `8081`.

### 4. Start the Financial Advisor service

Linux or macOS:

```bash
./mvnw spring-boot:run -pl FinancialAdvisorMicroservice
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -pl FinancialAdvisorMicroservice
```

The Financial Advisor service runs on port `8083`.

### 5. Start the API Gateway

Linux or macOS:

```bash
./mvnw spring-boot:run -pl ApiGateway
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -pl ApiGateway
```

The API Gateway runs on port `8080`.

### 6. Start Eureka, if needed

Linux or macOS:

```bash
./mvnw spring-boot:run -pl ServiceRegistry
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run -pl ServiceRegistry
```

Eureka runs on port `8761`. It is optional for the current direct local
configuration.

For the basic user workflow, start `LoanMicroservice` and `UserMicroservice`.
Start the other modules only when their features are needed.

## Application URLs

| Component | URL |
|---|---|
| User login | http://localhost:8082/login |
| User dashboard | http://localhost:8082/dashboard |
| Admin login | http://localhost:8081/admin-login |
| Admin dashboard | http://localhost:8081/dashboard |
| API Gateway | http://localhost:8080 |
| Eureka dashboard | http://localhost:8761 |

The loan and advisor APIs are available directly on their service ports.

## API overview

### User service

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/user/profile`
- `POST /api/loan/check-eligibility`
- `POST /api/loan/apply`
- `GET /api/loan/calculate-emi`
- `GET /api/loan/history`
- `GET /api/notifications`
- `GET /api/notifications/stream`

### Loan service

- `POST /api/loan/check-eligibility`
- `POST /api/loan/apply`
- `GET /api/loan/calculate-emi`
- `GET /api/loan/history`
- `GET /api/loan/all`
- `PUT /api/loan/{id}/decision`
- `GET /api/loan/{id}/audit`

### Admin service

- `POST /admin/admin-login`
- `GET /admin/users`
- `GET /api/admin/loans`
- `GET /api/admin/loans/{id}/audit`
- `PUT /api/admin/loans/{id}/decision`

## Verify the application

After starting the services, confirm that the required ports are listening.

On Linux or macOS:

```bash
ss -ltnp | grep -E ':8080|:8081|:8082|:8083|:8084|:8761'
```

On Windows:

```powershell
netstat -ano | findstr ":8082"
netstat -ano | findstr ":8084"
```

Test the public EMI endpoint:

```bash
curl "http://localhost:8084/api/loan/calculate-emi?principal=500000&rate=10.5&months=60"
```

Test the user login page:

```bash
curl -I http://localhost:8082/login
```

## Troubleshooting

### Loan applications cannot be loaded

Open the browser Developer Tools and inspect `/api/loan/history`.

- `401` means the JWT is missing, invalid, or expired.
- `403` means authorization rules rejected the request.
- `500` means the Loan service encountered an internal error.
- Connection refused means the User or Loan service is not running.

User JWTs currently have a 15-minute expiration. Log in again when the token
expires.

### A service fails to connect to MySQL

Check that MySQL is running and that the required databases exist. Confirm the
database username and password through environment variables.

### A service cannot validate a JWT

Confirm that `JWT_SECRET` has the same value in `UserMicroservice` and
`LoanMicroservice`. Restart both services after changing the secret.

### A port is already in use

Find the process using the required port, then stop only that process.

On Linux or macOS:

```bash
ss -ltnp | grep ':8084'
kill <PID>
```

On Windows:

```powershell
netstat -ano | findstr ":8084"
taskkill /PID <PID> /F
```

Replace `<PID>` with the process ID shown by the command.

### The build fails

Run a clean build from the repository root:

```bash
./mvnw clean install -DskipTests
```

Read the first Maven error carefully. A later error may be a consequence of an
earlier module or configuration failure.

## Documentation

- [Startup guide](STARTUP_GUIDE.md)
- [Quick command reference](QUICK_COMMANDS.md)
- [Architecture overview](ARCHITECTURE.md)
- [Command cheat sheet](COMMANDS_CHEAT_SHEET.md)

This README describes the current project structure and the current local
ports. If another guide contains a different port or module list, use the
configuration in the project and the values listed here.
