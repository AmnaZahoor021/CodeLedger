# CodeLedger
### AI-Powered Code Review and Technical Debt Tracker

CodeLedger is a web-based software project management and code analysis platform. It allows authenticated users to manage projects, submit source code, review potential code quality and security issues, and monitor technical debt through a centralized dashboard.

The system combines a Spring Boot REST API with a web-based frontend, secure authentication, persistent database storage, automated code analysis, and software quality engineering practices.

---

## 1. Project Overview

CodeLedger aims to make code review and technical debt monitoring more accessible by bringing project management, source code submissions, code analysis, review history, and technical debt reporting into one application.

The platform supports three source code languages:

- Java
- Python
- HTML

The backend exposes RESTful APIs, while the frontend provides an interface for managing projects and interacting with analysis results.

### Main Objectives

- Provide secure user registration and authentication.
- Allow users to create and manage their software projects.
- Support source code submission and validation.
- Identify potential security and code quality issues.
- Present code review findings with severity classifications.
- Maintain review history.
- Calculate and visualize technical debt.
- Allow users to manage profile information and notification preferences.

---

## 2. Key Features

### 2.1 Authentication and Security

- User registration and login.
- Password hashing using BCrypt.
- JWT-based authentication.
- Stateless session management.
- Protected API endpoints.
- User-specific resource ownership checks.
- Request validation and centralized exception handling.

### 2.2 Project Management

- Create new projects.
- View projects belonging to the authenticated user.
- Retrieve individual project details.
- Update project information.
- Delete projects.
- Enforce project ownership.

### 2.3 Code Submission

- Submit source code to an existing project.
- Support Java, Python, and HTML.
- Validate submitted code and associated request data.
- Associate submissions with their projects.
- Retrieve project submissions.
- Enforce ownership before accessing project submissions.

### 2.4 Code Review and Analysis

- Analyze submitted source code.
- Use language-specific analysis components.
- Apply AI-assisted analysis for additional findings.
- Identify potential security and code quality issues.
- Classify findings by severity.
- Display review results and quality scores.
- Maintain review history.

### 2.5 Technical Debt Tracking

- Calculate technical debt from recorded findings.
- Track findings by severity.
- Display overall debt levels.
- Present project-wise technical debt information.
- Monitor code quality and review statistics.

### 2.6 Dashboard and Settings

- Centralized dashboard for project and review information.
- Recent review information.
- Project and submission statistics.
- Technical debt summaries.
- Profile information management.
- Password change functionality.
- Notification preference management.
- Logout functionality.

**Note:** Notification preferences are persisted by the application. Actual email delivery requires a separately configured notification service.

---

## 3. Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 4.2.0 |
| Security | Spring Security |
| Authentication | JSON Web Tokens (JWT) |
| Password Security | BCrypt |
| Persistence | Spring Data JPA |
| Database | MySQL 8 |
| Frontend | HTML, CSS, JavaScript |
| Build Management | Maven |
| Unit Testing | JUnit 5 |
| Mocking | Mockito |
| Integration Testing | Spring Boot Test, MockMvc |
| Test Database | H2 |
| Code Coverage | JaCoCo 0.8.14 |
| Static Analysis | Checkstyle, PMD, SpotBugs |

---

## 4. System Architecture

CodeLedger follows a layered architecture.

### Presentation Layer
The frontend provides the user interface for authentication, project management, code submission, review history, technical debt, and settings.

### Controller Layer
REST controllers receive HTTP requests, validate incoming data, and coordinate application operations.

### Service Layer
The service layer contains the main application logic, including authentication, project management, code submission, analysis, code review, settings, and technical debt calculations.

### Repository Layer
Spring Data JPA repositories provide database access for application entities.

### Database Layer
MySQL stores persistent application data, including users, projects, submissions, reviews, findings, and related information.

### Security Layer
Spring Security and JWT authentication protect application endpoints and enforce authenticated access.

---

## 5. Project Structure

```text
codeledger/
│
├── src/
│   ├── main/
│   │   ├── java/com/codeledger/
│   │   │   │
│   │   │   ├── CodeledgerApplication.java
│   │   │   │
│   │   │   ├── config/
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── SecurityConfig.java
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── CodeReviewController.java
│   │   │   │   ├── CodeSubmissionController.java
│   │   │   │   ├── HealthController.java
│   │   │   │   ├── ProjectController.java
│   │   │   │   ├── SettingsController.java
│   │   │   │   └── TechnicalDebtController.java
│   │   │   │
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       ├── java/com/codeledger/
│       └── resources/
│
├── frontend/
│   ├── assets/
│   │   ├── css/
│   │   ├── js/
│   │   └── images/
│   │
│   ├── analytics.html
│   ├── bug_details.html
│   ├── bug_reports.html
│   ├── dashboard.html
│   ├── index.html
│   ├── login.html
│   ├── my_projects.html
│   ├── review_history.html
│   ├── settings.html
│   ├── signup.html
│   ├── submit_code.html
│   └── technical_debt.html
│
├── SQE_Evidence/
│   └── Static_Analysis/
│
├── pom.xml
├── mvnw
└── README.md
```

---

## 6. Database Configuration

CodeLedger uses MySQL for persistent application data.

### Database Details

| Property | Value |
|---|---|
| Database System | MySQL Community Server 8 |
| Database Name | `codeledger_db` |
| Database Access | Spring Data JPA |
| Test Database | H2 in-memory database |

### Required Environment Variables

The application requires:

- `DB_PASSWORD` — password for the configured MySQL database user.
- `CODELEDGER_JWT_SECRET` — Base64-encoded JWT signing secret.

Sensitive credentials must never be committed to source control.

The application configuration reads these values through environment variable placeholders rather than storing actual secrets in the source code.

### Local Environment Setup

The development environment uses a protected environment file:

```bash
~/.config/codeledger/environment.sh
```

Load the configured variables before starting the backend:

```bash
source ~/.config/codeledger/environment.sh
```

The test profile uses H2 to keep automated test data separate from the development MySQL database.

---

## 7. API Overview

The backend exposes RESTful endpoints.

### Health and Authentication

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check backend availability |
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate a user |

### Project Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/projects` | Create a project |
| GET | `/api/projects` | Retrieve the authenticated user's projects |
| GET | `/api/projects/{projectId}` | Retrieve an individual project |
| PUT | `/api/projects/{projectId}` | Update a project |
| DELETE | `/api/projects/{projectId}` | Delete a project |

### Code Submission

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/projects/{projectId}/submissions` | Submit source code |
| GET | `/api/projects/{projectId}/submissions` | Retrieve project submissions |

### Settings

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/settings` | Retrieve user settings |
| PUT | `/api/settings/profile` | Update profile information |
| PUT | `/api/settings/password` | Change account password |
| PUT | `/api/settings/notifications` | Update notification preferences |

Code review and technical debt functionality are also exposed through dedicated REST controllers.

### Authentication Header

Protected endpoints require a valid JWT access token:

```http
Authorization: Bearer <access-token>
```

---

## 8. Running the Application

### Prerequisites

- Java Development Kit 21
- MySQL 8
- Maven (or the included Maven Wrapper)
- A configured database
- Required environment variables

### Step 1: Navigate to the Project

```bash
cd ~/Projects/codeledger
```

### Step 2: Load Environment Variables

```bash
source ~/.config/codeledger/environment.sh
```

### Step 3: Start the Backend

```bash
./mvnw spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### Step 4: Start the Frontend

Open another terminal:

```bash
cd ~/Projects/codeledger/frontend
python3 -m http.server 5500
```

Open the frontend in a browser:

```text
http://localhost:5500
```

### Step 5: Build the Application

To build and verify the backend:

```bash
./mvnw clean verify
```

The packaged application is generated at:

```text
target/codeledger-0.0.1-SNAPSHOT.jar
```

---

## 9. Software Quality Engineering and Testing

CodeLedger includes automated testing to evaluate application correctness, security, and reliability.

### Testing Technologies

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- H2

### Test Coverage Areas

The automated test suite covers:

- User registration and authentication.
- JWT generation and validation.
- Authentication filters.
- Project management.
- Project ownership and authorization.
- Code submission and validation.
- Code review services.
- AI-assisted analysis validation.
- Language-specific code analysis.
- Technical debt calculations.
- Settings management.
- Security restrictions.
- Exception handling.

### Latest Recorded Full Test Results

The latest recorded full Maven test run completed successfully with the following results:

| Metric | Result |
|---|---:|
| Automated tests | 92 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build result | SUCCESS |

A subsequent focused AI analysis test run also completed successfully:

| Metric | Result |
|---|---:|
| Focused AI analysis tests | 19 |
| Failures | 0 |
| Errors | 0 |

These are separate recorded test runs; the focused tests should not be added to the full-suite count without a new complete test run.

### JaCoCo Coverage Results

Latest recorded full-suite coverage:

| Coverage Metric | Coverage |
|---|---:|
| Instruction Coverage | 96.92% |
| Branch Coverage | 90.38% |
| Line Coverage | 97.09% |

### Static Analysis Results

| Tool | Recorded Result |
|---|---|
| Checkstyle | 0 violations |
| PMD | 0 violations |
| SpotBugs | 8 remaining reviewed findings |

The remaining SpotBugs findings were reviewed and documented in the project's static-analysis evidence.

---

## 10. Quality Evidence and Reports

The project maintains supporting software quality evidence.

The `SQE_Evidence/Static_Analysis/` directory contains static-analysis reports and supporting evidence, including:

- Checkstyle reports.
- PMD reports.
- SpotBugs reports.
- Before-and-after analysis evidence.
- Findings documentation.

### Maven Test Reports

Generated at:

```text
target/surefire-reports/
```

### JaCoCo Coverage Reports

Generated at:

```text
target/site/jacoco/
```

To open the HTML coverage report:

```bash
xdg-open target/site/jacoco/index.html
```

---

## 11. Security Considerations

Security is incorporated into the application architecture.

- Passwords are hashed using BCrypt.
- JWT signing secrets are supplied through environment variables.
- Protected endpoints require authentication.
- Stateless session management is used.
- Users are restricted to their own authorized resources.
- Request data is validated.
- Centralized exception handling provides consistent error responses.
- Automated tests verify important authentication and authorization rules.
- Test database configuration is separated from development database configuration.

Actual passwords and signing secrets must never be included in README files, source files, screenshots, or version-controlled configuration.

---

## 12. Current Scope and Limitations

The current implementation focuses on local development and the core CodeLedger workflow.

- Supported source languages are Java, Python, and HTML.
- Analysis findings may require manual review because automated and AI-assisted analysis can produce false positives or miss issues.
- Notification preferences are stored, but actual email delivery requires separate service configuration.
- The documented execution environment uses local backend and frontend servers.
- A publicly accessible production deployment is not documented here.

---

## 13. Future Enhancements

Potential future improvements include:

- Additional programming language support.
- More advanced static analysis rules.
- Improved AI-assisted finding validation.
- Configurable notification delivery.
- Enhanced analytics and reporting.
- Production deployment and monitoring.
- Additional integration and security testing.
- Automated backup and recovery workflows.

---

## 14. Conclusion

CodeLedger brings together project management, source code submission, code review, and technical debt tracking in a single web-based platform.

Its implementation combines a layered Spring Boot backend, secure JWT authentication, MySQL persistence, a web frontend, automated analysis components, and software quality engineering practices.

Automated tests, code coverage measurement, and static-analysis tools support the evaluation of the system's correctness and maintainability.

The project provides a foundation for improving code quality, identifying potential issues, and making technical debt more visible throughout software development.
