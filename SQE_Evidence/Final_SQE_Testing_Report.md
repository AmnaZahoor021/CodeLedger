# CodeLedger – Final Software Quality Engineering Testing Report

## 1. Introduction

CodeLedger is a backend application designed to support project management, code submissions, automated code analysis, code reviews, and technical debt tracking.

Software Quality Engineering practices were applied throughout development to evaluate functionality, reliability, security, maintainability, and code quality.

The testing process included unit testing, integration testing, security testing, code coverage measurement, and static code analysis.

## 2. Testing Approach and Tools

The following tools and frameworks were used:

| Tool | Purpose |
|---|---|
| JUnit 5 | Automated unit and integration testing |
| Mockito | Mocking dependencies during unit testing |
| Spring Boot Test | Application and service integration testing |
| MockMvc | REST API and security testing |
| JaCoCo | Code coverage measurement |
| Checkstyle | Coding-standard verification |
| PMD | Detection of potential code-quality issues |
| SpotBugs | Detection of potential software defects |
| Maven | Build automation and test execution |

## 3. Functional and Automated Testing

### 3.1 Authentication Testing

Authentication functionality was tested to verify:

- User registration.
- User login.
- Password hashing using BCrypt.
- JWT generation and validation.
- Rejection of invalid credentials.
- Expired and malformed token handling.
- Protection of authenticated endpoints.

### 3.2 Project Management Testing

Project-related functionality was tested to verify:

- Project creation.
- Retrieving projects.
- Updating project information.
- Deleting projects.
- Project ownership enforcement.
- Rejection of unauthorized access to another user's projects.

### 3.3 Code Submission Testing

Code submission functionality was tested to verify:

- Submitting source code to an existing project.
- Retrieving project submissions.
- Rejecting invalid file names, programming languages, and source code.
- Enforcing input length restrictions.
- Accepting the supported languages: Java, Python, and HTML.
- Rejecting unsupported languages, including JavaScript.
- Rejecting unauthenticated requests.
- Enforcing project ownership restrictions.

### 3.4 Code Review and Analysis Testing

The automated code analysis and review functionality was tested to verify:

- Java source-code analysis.
- Python source-code analysis.
- HTML source-code analysis.
- Detection of selected security and code-quality issues.
- Generation of findings with severity levels.
- Generation of code quality scores.
- Review history retrieval.
- Retrieval of individual code reviews.
- Rejection of unauthorized review requests.
- Handling of unsupported languages and empty source code.

The analysis engine examines submitted source code as text and does not execute user-submitted programs.

### 3.5 Technical Debt Testing

Technical debt functionality was tested to verify:

- Calculation of total findings.
- Counting findings by severity.
- Calculation of average quality scores.
- Comparison of current and previous review scores.
- Identification of improving, declining, and stable trends.
- Calculation of technical debt points.
- Classification of technical debt levels.
- Enforcement of project ownership.

### 3.6 Service and Security Unit Testing

Additional unit and integration tests cover:

- Authentication service behavior.
- JWT generation and validation.
- Expired and malformed tokens.
- Custom user details loading.
- JWT authentication filter behavior.
- Project service behavior.
- Code submission service behavior.
- Code review service behavior.
- Technical debt service behavior.
- Project, submission, review, and technical debt security controls.

## 4. Automated Test Results

The complete Maven verification completed successfully.

| Metric | Final Result |
|---|---:|
| Total Tests | 92 |
| Passed | 92 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build Status | BUILD SUCCESS |

The test suite includes unit tests, security tests, and integration tests covering the implemented backend functionality.

The verification process also successfully generated the executable Spring Boot JAR and JaCoCo coverage reports.

## 5. Code Coverage Analysis

JaCoCo was used to measure code coverage after the final test execution.

### Final Coverage Results

| Coverage Metric | Covered | Total | Percentage |
|---|---:|---:|---:|
| Instructions | 2559 | 2662 | 96.13% |
| Branches | 133 | 148 | 89.86% |
| Lines | 724 | 751 | 96.40% |
| Methods | 197 | 213 | 92.49% |

### Coverage Discussion

The results demonstrate strong test coverage across the application.

- Instruction coverage of 96.13% indicates that most executable instructions were exercised.
- Branch coverage of 89.86% indicates that most measured conditional branches were covered.
- Line coverage of 96.40% indicates that most executable source lines were tested.
- Method coverage of 92.49% indicates that most methods were exercised.

The remaining uncovered instructions, branches, lines, and methods primarily include application startup and certain framework-related, entity, and conditional execution paths.

The project was not modified solely to increase coverage artificially. Testing focused on meaningful application behavior and security requirements.

## 6. Static Code Analysis

Three static analysis tools were used to evaluate source-code quality.

### 6.1 Checkstyle

Checkstyle was used to identify coding-standard and formatting violations.

**Final result: 0 violations.**

Before-fix and after-fix reports are available in:

`SQE_Evidence/Static_Analysis/Checkstyle/`

### 6.2 PMD

PMD was used to identify potential programming issues and maintainability problems.

**Final result: 0 violations.**

The evidence includes before-fix and after-fix reports, along with screenshots.

Location:

`SQE_Evidence/Static_Analysis/PMD/`

### 6.3 SpotBugs

SpotBugs was used to identify potential defects and suspicious code patterns.

The final report contains eight findings:

- Seven priority 2 findings.
- One priority 3 finding.

The findings were reviewed individually. They primarily concern Spring dependency injection, Spring Security configuration, and JPA entity relationships.

One finding was resolved by making `JwtService` final. The remaining findings were reviewed and documented with technical justifications.

The remaining findings were retained where changes could interfere with framework-managed dependency injection or persistence relationships.

Evidence and explanations are available in:

`SQE_Evidence/Static_Analysis/SpotBugs/`

## 7. Security Testing

Security-related testing focused on:

- BCrypt password hashing.
- JWT authentication.
- JWT signature verification.
- Token expiration.
- Rejection of malformed or invalid tokens.
- Unauthorized request rejection.
- Project ownership enforcement.
- Code submission ownership enforcement.
- Code review ownership enforcement.
- Technical debt access restrictions.
- Input validation.
- Supported programming language validation.

The automated tests verify that users cannot access projects, submissions, or associated review information belonging to other users.

Submitted source code is analyzed without executing it on the application server.

## 8. Evidence and Reports

The following evidence is maintained within the project:

| Evidence | Location |
|---|---|
| Checkstyle reports | `SQE_Evidence/Static_Analysis/Checkstyle/` |
| PMD reports and screenshots | `SQE_Evidence/Static_Analysis/PMD/` |
| SpotBugs reports | `SQE_Evidence/Static_Analysis/SpotBugs/` |
| SpotBugs justifications | `SQE_Evidence/Static_Analysis/SpotBugs/SpotBugs_Findings_Justification.txt` |
| Automated test reports | `target/surefire-reports/` |
| JaCoCo HTML report | `target/site/jacoco/index.html` |
| JaCoCo XML report | `target/site/jacoco/jacoco.xml` |
| JaCoCo CSV report | `target/site/jacoco/jacoco.csv` |
| Executable application JAR | `target/codeledger-0.0.1-SNAPSHOT.jar` |

## 9. Conclusion

The CodeLedger backend successfully completed its final automated Maven verification with 92 passing tests and no failures, errors, or skipped tests.

The JaCoCo analysis reported:

- 96.13% instruction coverage.
- 89.86% branch coverage.
- 96.40% line coverage.
- 92.49% method coverage.

Checkstyle and PMD reported zero remaining violations. SpotBugs findings were reviewed and documented with technical justifications.

The testing and static analysis activities provide evidence that the implemented backend functionality, authentication mechanisms, project ownership controls, code submission operations, automated code review functionality, and technical debt tracking have been evaluated through automated quality assurance practices.

**Final Build Status: BUILD SUCCESS**

**Final Test Status: 92 PASSED, 0 FAILED, 0 ERRORS, 0 SKIPPED**
