# Contributing Guidelines

This document defines the development standards, Git workflow, coding conventions, and contribution process for this project.

All developers are expected to follow these guidelines to maintain code quality, consistency, and project stability.

## 1. Development Environment

### Prerequisites

- Java JDK 17 or later (follow the version configured by the project).
- Spring Boot (follow the version defined in `pom.xml` or `build.gradle`).
- Maven or Gradle.
- Git.
- Docker & Docker Compose (if required).
- PostgreSQL / MySQL (depending on project configuration).
- IntelliJ IDEA or another Java-compatible IDE.

### Setup

1. Clone the repository:

   ```bash
   git clone <repository-url>
   cd <project-directory>
   ```

2. Configure environment variables and application configuration.

3. Install dependencies and build the project.

   **Maven:**

   ```bash
   ./mvnw clean install
   ```

   **Gradle:**

   ```bash
   ./gradlew clean build
   ```

4. Run the application.

   **Maven:**

   ```bash
   ./mvnw spring-boot:run
   ```

   **Gradle:**

   ```bash
   ./gradlew bootRun
   ```

## 2. Git Workflow

### Branch Naming Convention

Use the following naming conventions:

| Branch | Purpose |
|---|---|
| `main` | Production-ready code |
| `develop` | Integration branch |
| `feature/<ticket>-<description>` | New features |
| `bugfix/<ticket>-<description>` | Bug fixes |
| `hotfix/<description>` | Urgent production fixes |
| `refactor/<description>` | Code refactoring |
| `docs/<description>` | Documentation changes |

Examples:

```text
feature/RBAC-101-user-management
bugfix/RBAC-102-fix-login
hotfix/fix-token-validation
refactor/optimize-user-service
docs/update-api-documentation
```

### Branch Rules

- Never commit directly to `main` or `develop`.
- Create a new branch from the appropriate base branch.
- Keep branches focused on a single task.
- Pull or rebase the latest changes before creating a Pull Request.
- Delete merged branches when they are no longer needed.

## 3. Commit Convention

Follow Conventional Commits.

Format:

```text
<type>(<scope>): <description>
```

Common commit types:

| Type | Description |
|---|---|
| `feat` | Add a new feature |
| `fix` | Fix a bug |
| `refactor` | Refactor existing code |
| `perf` | Improve performance |
| `test` | Add or update tests |
| `docs` | Update documentation |
| `style` | Formatting changes without logic changes |
| `build` | Build system or dependency changes |
| `ci` | CI/CD configuration changes |
| `chore` | Maintenance tasks |

Examples:

```bash
feat(auth): implement JWT authentication
fix(user): handle missing user validation
refactor(permission): simplify permission service
test(auth): add login service unit tests
docs(api): update authentication documentation
```

Guidelines:

- Use clear and descriptive commit messages.
- Keep commits small and focused.
- Avoid committing generated files, build artifacts, or secrets.
- Do not include unrelated changes in the same commit.

## 4. Java Coding Standards

### General Rules

- Follow Java naming conventions.
- Use meaningful class, method, and variable names.
- Keep methods small and focused on a single responsibility.
- Avoid duplicated code.
- Prefer clean, readable, and maintainable code.
- Avoid unnecessary complexity and premature optimization.
- Do not leave unused imports, variables, or dead code.

### Naming Conventions

| Element | Convention | Example |
|---|---|---|
| Package | lowercase | `com.example.user` |
| Class | PascalCase | `UserService` |
| Interface | PascalCase | `UserRepository` |
| Method | camelCase | `findUserById()` |
| Variable | camelCase | `userId` |
| Constant | UPPER_SNAKE_CASE | `MAX_LOGIN_ATTEMPTS` |
| Enum | PascalCase | `UserStatus` |

### Code Formatting

- Use 4 spaces for indentation.
- Follow the project's Java formatter configuration.
- Keep lines reasonably short.
- Use braces for control structures.
- Avoid deeply nested conditions.
- Use `final` where it improves clarity and prevents unintended reassignment.

### Java Best Practices

- Prefer constructor injection over field injection.
- Use `Optional` appropriately for potentially absent return values.
- Use `BigDecimal` for financial calculations.
- Use Java Time API (`LocalDate`, `LocalDateTime`, `Instant`) instead of legacy date APIs.
- Use try-with-resources for resource management.
- Handle exceptions explicitly.
- Avoid catching generic `Exception` unless there is a clear reason.
- Avoid exposing internal exception details to API clients.

## 5. Spring Boot Architecture

Follow the existing project architecture. A typical layered architecture may look like:

```text
src/main/java/com/example/project/
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── mapper/
├── repository/
├── service/
│   └── impl/
└── util/
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handle HTTP requests and responses |
| DTO | Define request and response structures |
| Service | Implement business logic |
| Repository | Handle database operations |
| Entity | Represent database entities |
| Mapper | Convert between entities and DTOs |
| Config | Manage application configuration |
| Exception | Handle application exceptions |

### Architecture Rules

- Controllers should not contain business logic.
- Services should own business rules and transaction boundaries where appropriate.
- Repositories should focus on data access.
- Do not expose JPA entities directly through REST APIs.
- Use DTOs for API requests and responses.
- Use `@Transactional` where transaction management is required.
- Avoid circular dependencies between components.
- Keep business logic independent of HTTP-specific concerns where practical.

## 6. REST API Guidelines

- Follow RESTful API design principles.
- Use appropriate HTTP methods:
  - `GET`: Retrieve resources.
  - `POST`: Create resources.
  - `PUT`: Replace resources.
  - `PATCH`: Partially update resources.
  - `DELETE`: Delete resources.
- Use appropriate HTTP status codes.
- Validate incoming requests using Bean Validation.
- Use consistent response structures.
- Document APIs using OpenAPI / Swagger when available.
- Do not expose sensitive information in API responses.

Example:

```java
@PostMapping("/users")
public ResponseEntity<UserResponse> createUser(
        @Valid @RequestBody CreateUserRequest request) {

    UserResponse response = userService.createUser(request);

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
}
```

## 7. Database Guidelines

- Use database migrations for schema changes.
- Prefer Flyway or Liquibase when configured.
- Avoid modifying production database schemas manually.
- Use meaningful table and column names.
- Define appropriate indexes and constraints.
- Avoid N+1 query problems.
- Review query performance for complex database operations.
- Do not store passwords in plain text.
- Never commit database credentials or sensitive configuration.

## 8. Exception Handling and Logging

- Use centralized exception handling with `@RestControllerAdvice`.
- Create meaningful custom exceptions where appropriate.
- Return consistent error responses.
- Use SLF4J for application logging.
- Use appropriate log levels:
  - `ERROR`: Unexpected failures.
  - `WARN`: Potential problems.
  - `INFO`: Important application events.
  - `DEBUG`: Debugging information.
- Never log passwords, access tokens, or sensitive personal information.
- Avoid using `System.out.println()` for application logging.

## 9. Testing Requirements

All new features and bug fixes should include appropriate tests.

### Test Types

- Unit Tests: Test individual classes and business logic.
- Integration Tests: Test interactions between application components.
- API Tests: Test REST endpoints and HTTP responses.

### Testing Guidelines

- Use JUnit 5.
- Use Mockito when mocking dependencies is appropriate.
- Use Spring Boot Test for integration testing.
- Use meaningful test names.
- Cover success cases, failure cases, and edge cases.
- Avoid tests that depend on execution order.

Example:

```bash
# Maven
./mvnw test

# Gradle
./gradlew test
```

## 10. Pull Request Guidelines

Before creating a Pull Request, ensure that:

- The code follows project coding standards.
- The application builds successfully.
- Relevant tests pass.
- No unnecessary files or sensitive information are included.
- The changes are focused and well documented.
- Related issues or task IDs are referenced.

### Pull Request Title

Use a descriptive title:

```text
[RBAC-101] feat: implement user management
```

### Pull Request Description

Include the following information:

```markdown
## Summary
Describe what has changed.

## Changes
- Added ...
- Updated ...
- Fixed ...

## Testing
- [ ] Unit tests passed
- [ ] Integration tests passed
- [ ] Manual testing completed

## Related Issues
- RBAC-101

## Screenshots
Add screenshots if applicable.
```

### Code Review

- At least one approval is recommended before merging.
- Address review comments before merging.
- Do not merge unresolved discussions.
- Resolve merge conflicts before merging.
- Follow the repository's branch protection rules.

## 11. Security Guidelines

- Never commit `.env` files containing real credentials.
- Never commit passwords, API keys, private keys, or access tokens.
- Use environment variables or a secure secret management solution.
- Validate and sanitize external input.
- Apply authentication and authorization where required.
- Follow the principle of least privilege.
- Review dependency vulnerabilities regularly.

If a secret is accidentally committed, removing it in a subsequent commit is not sufficient. The exposed credential must be rotated or revoked, and the Git history should be addressed according to the project's security procedure.

## 12. Documentation

Update documentation whenever changes affect:

- Application configuration.
- API endpoints.
- Database schema.
- Business logic or workflows.
- Deployment procedures.
- Development setup.

Keep documentation accurate and consistent with the actual implementation.

## 13. Final Checklist

Before submitting your contribution:

- [ ] Code follows Java and Spring Boot conventions.
- [ ] No unnecessary code or files are included.
- [ ] No secrets or credentials are committed.
- [ ] Application builds successfully.
- [ ] Unit tests pass.
- [ ] Integration tests pass where applicable.
- [ ] API documentation is updated if necessary.
- [ ] Commit messages follow Conventional Commits.
- [ ] Pull Request description is complete.

---

Thank you for contributing to this project!

Let's keep the codebase clean, secure, consistent, and maintainable.