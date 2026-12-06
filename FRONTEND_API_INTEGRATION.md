# CodeLedger – Frontend API Integration Guide

## 1. Backend Configuration

**Local Base URL**

`http://localhost:8080`

All API requests should use this base URL.

For authenticated endpoints, include:

```http
Authorization: Bearer YOUR_ACCESS_TOKEN
Content-Type: application/json
```

Do not include the Authorization header for registration, login, or health checks.

---

## 2. Health Check

### Check Backend Status

**GET** `/api/health`

Authentication: Not required.

Example response:

```text
CodeLedger backend is running successfully!
```

---

## 3. Authentication

### 3.1 Register User

**POST** `/api/auth/register`

Authentication: Not required.

Request:

```json
{
  "name": "Amna",
  "email": "amna@example.com",
  "password": "SecurePass123"
}
```

Validation:
- Name is required.
- Email must be valid.
- Password must contain at least 8 characters.

Example response:

```json
{
  "message": "Registration successful",
  "userId": 1,
  "name": "Amna",
  "email": "amna@example.com",
  "accessToken": null
}
```

The exact message depends on the authentication service implementation.

### 3.2 Login User

**POST** `/api/auth/login`

Authentication: Not required.

Request:

```json
{
  "email": "amna@example.com",
  "password": "SecurePass123"
}
```

Example response:

```json
{
  "message": "Login successful",
  "userId": 1,
  "name": "Amna",
  "email": "amna@example.com",
  "accessToken": "JWT_TOKEN_HERE"
}
```

The frontend must use the returned `accessToken` for authenticated requests.

### Authentication Flow

1. User registers an account.
2. User logs in.
3. Backend returns an access token.
4. Frontend uses the token in the Authorization header.
5. Protected endpoints verify the token.
6. If authentication fails, the backend rejects the request.

---

## 4. Project Management

All project endpoints require JWT authentication.

### 4.1 Create Project

**POST** `/api/projects`

Request:

```json
{
  "name": "CodeLedger",
  "description": "AI-assisted code review and technical debt tracking"
}
```

Response fields:

```json
{
  "id": 1,
  "name": "CodeLedger",
  "description": "AI-assisted code review and technical debt tracking",
  "userId": 1,
  "createdAt": "2026-11-23T10:30:00",
  "updatedAt": "2026-11-23T10:30:00"
}
```

### 4.2 Get All Projects

**GET** `/api/projects`

Returns a list of projects belonging to the authenticated user.

### 4.3 Get Project by ID

**GET** `/api/projects/{projectId}`

Example:

`/api/projects/1`

### 4.4 Update Project

**PUT** `/api/projects/{projectId}`

Request:

```json
{
  "name": "CodeLedger Updated",
  "description": "Updated project description"
}
```

### 4.5 Delete Project

**DELETE** `/api/projects/{projectId}`

Example:

`/api/projects/1`

Successful response: `204 No Content`.

---

## 5. Code Submission

All code submission endpoints require JWT authentication.

### 5.1 Submit Source Code

**POST** `/api/projects/{projectId}/submissions`

Example:

`/api/projects/1/submissions`

Request:

```json
{
  "fileName": "Example.java",
  "language": "Java",
  "sourceCode": "public class Example { public static void main(String[] args) { System.out.println(\"Hello\"); } }"
}
```

Supported languages:

- Java
- Python
- HTML

Validation:
- File name is required and cannot exceed 255 characters.
- Language must be supported.
- Source code is required.
- Source code cannot exceed 100,000 characters.

### 5.2 Get Project Submissions

**GET** `/api/projects/{projectId}/submissions`

Returns submissions associated with the specified project.

Response fields:

```json
{
  "id": 1,
  "fileName": "Example.java",
  "language": "Java",
  "sourceCode": "public class Example { }",
  "projectId": 1,
  "submittedAt": "2026-11-23T10:30:00"
}
```

---

## 6. Automated Code Review

All code review endpoints require JWT authentication.

### 6.1 Run Code Review

**POST**

`/api/projects/{projectId}/submissions/{submissionId}/reviews`

Example:

`/api/projects/1/submissions/1/reviews`

No request body is required.

The backend analyzes the previously submitted source code.

Successful response:

```json
{
  "id": 1,
  "submissionId": 1,
  "qualityScore": 85,
  "summary": "Code review completed. Findings detected.",
  "createdAt": "2026-11-23T10:35:00",
  "findings": [
    {
      "id": 1,
      "ruleCode": "JAVA-SEC-002",
      "title": "Hardcoded Secret",
      "description": "A possible hardcoded credential was detected.",
      "recommendation": "Use secure configuration or environment variables.",
      "severity": "HIGH",
      "lineNumber": 5
    }
  ]
}
```

The example is illustrative; actual findings depend on submitted source code.

### 6.2 Get Review History

**GET**

`/api/projects/{projectId}/submissions/{submissionId}/reviews`

Returns previous reviews for the specified submission.

### 6.3 Get Individual Review

**GET**

`/api/projects/{projectId}/submissions/{submissionId}/reviews/{reviewId}`

Returns the selected review and its findings.

### Finding Severity Levels

The backend supports:

| Severity | Meaning |
|---|---|
| CRITICAL | Serious security or code issue |
| HIGH | Important issue requiring attention |
| MEDIUM | Moderate quality or security concern |
| LOW | Minor issue |

### Quality Score

The current rule-based scoring system starts at 100 and deducts points according to finding severity:

| Severity | Deduction |
|---|---:|
| CRITICAL | 25 |
| HIGH | 15 |
| MEDIUM | 8 |
| LOW | 3 |

The score cannot fall below zero.

**Important:** This is a rule-based quality estimate, not an AI-generated score or a formal industry-standard measurement.

---

## 7. Technical Debt Dashboard

### Get Project Technical Debt

**GET** `/api/projects/{projectId}/technical-debt`

Authentication: JWT required.

Example:

`/api/projects/1/technical-debt`

Response:

```json
{
  "projectId": 1,
  "projectName": "CodeLedger",
  "totalSubmissions": 5,
  "reviewedSubmissions": 4,
  "totalFindings": 12,
  "criticalFindings": 1,
  "highFindings": 3,
  "mediumFindings": 5,
  "lowFindings": 3,
  "averageQualityScore": 82.5,
  "previousAverageQualityScore": 78.0,
  "trend": "IMPROVING",
  "debtPoints": 100,
  "debtLevel": "CRITICAL"
}
```

The numbers above are illustrative.

### Dashboard Fields

| Field | Description |
|---|---|
| totalSubmissions | Total submitted code files |
| reviewedSubmissions | Submissions with reviews |
| totalFindings | Total findings in latest reviews |
| criticalFindings | Critical findings |
| highFindings | High-severity findings |
| mediumFindings | Medium-severity findings |
| lowFindings | Low-severity findings |
| averageQualityScore | Average latest review score |
| previousAverageQualityScore | Average previous review score for comparable submissions |
| trend | Quality trend |
| debtPoints | Calculated technical debt points |
| debtLevel | Overall debt classification |

### Trend Values

- `IMPROVING`
- `DECLINING`
- `STABLE`
- `INSUFFICIENT_DATA`

### Debt Levels

- `LOW`
- `MODERATE`
- `HIGH`
- `CRITICAL`

---

## 8. HTTP Status Codes

The frontend should handle these HTTP responses:

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource successfully created |
| 204 | Successful deletion; no response body |
| 400 | Invalid request or validation failure |
| 401 | Missing or invalid authentication |
| 403 | Authenticated user does not have permission |
| 404 | Requested resource not found |
| 500 | Internal server error |

For validation errors, display useful messages to the user rather than exposing raw server details.

---

## 9. Frontend Integration Recommendations

### Authentication
- Implement registration and login screens.
- Store and manage the access token securely.
- Attach the token to authenticated API requests.
- Handle expired or invalid tokens by redirecting to login.
- Never log passwords or expose credentials.

### Dashboard
- Display the user's projects.
- Show submission counts.
- Display quality scores.
- Show technical debt levels.
- Present severity-based finding counts.
- Visualize quality trends.

### Code Review
- Allow users to select a project.
- Allow users to submit Java, Python, or HTML source code.
- Display review findings.
- Show severity badges.
- Display line numbers and recommendations.
- Allow users to view review history.

### Error Handling
- Handle 400 validation errors.
- Handle 401 authentication errors.
- Handle 403 authorization errors.
- Handle 404 missing resources.
- Display user-friendly error messages.

---

## 10. Important Integration Notes

1. All project, submission, review, and technical debt operations are scoped to the authenticated user.
2. The frontend must not assume that changing a project ID grants access to another user's project.
3. Code review is initiated using an existing submission ID.
4. Review history is maintained for individual submissions.
5. The currently implemented analysis engine supports Java, Python, and HTML only.
6. Code analysis is rule-based; AI-generated explanations have not yet been integrated.
7. The backend must be configured for the frontend's browser origin if frontend and backend run on different origins. CORS configuration should be verified before browser integration.

**Backend verification:** The latest completed Maven verification reported 92 tests passed, zero failures, zero errors, and zero skipped tests.
