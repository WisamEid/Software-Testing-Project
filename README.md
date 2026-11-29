# Software Testing Semester Project – Ticket Booking System

This repository contains the team's implementation and tests for Milestone 1 of the Software Testing semester project.

## Requirements

- Windows 11 (64-bit)
- Java JDK 17 or later
- Apache Maven 3.9 or later
- Git for Windows

## Verify the Development Environment

Open **Windows Command Prompt (CMD)** and run:

```cmd
java -version
mvn -version
git --version
```

Verify that Java 17 or later and Maven 3.9 or later are available.

## Build and Run Tests

From the repository root directory, execute:

```cmd
mvn clean test
```

This command cleans previous build output, compiles the production and test source files, and executes the automated tests.

A successful execution ends with:

```text
BUILD SUCCESS
```

## Generate the JaCoCo Coverage Report

The JaCoCo report is generated during the configured Maven test lifecycle. It is also possible to run:

```cmd
mvn clean test jacoco:report
```

Open the generated HTML report at:

```text
target\site\jacoco\index.html
```

## Project Structure

- `src/main/java/edu/course/booking/` – Booking system production code.
- `src/test/java/edu/course/booking/` – Booking system unit tests.
- `src/main/java/edu/course/example/` – Starter example code.
- `src/test/java/edu/course/example/` – Starter example tests.
- `docs/guides/` – Project guides.
- `docs/templates/` – Report and submission templates.

## Testing Approach

The project uses JUnit 5 for automated tests and Mockito for dependency mocking and interaction verification.

The booking tests cover successful bookings, invalid booking requests, sold-out events, and payment failures.

The tests verify both returned results and interactions with the injected dependencies.

## Development Workflow

1. Review the official project requirements and relevant guides.
2. Implement and test one required behavior at a time.
3. Follow the Red-Green-Refactor approach where applicable.
4. Use meaningful Git commit messages.
5. Run `mvn clean test` before pushing changes.
6. Keep the Team Contribution Matrix and AI Use Log accurate and updated.

## Important Notes

- Run build and test commands from Windows CMD.
- Do not commit passwords, access tokens, or other credentials.
- Do not commit generated build output such as the `target/` directory.
- Every team member must use their own Git identity for their contributions.
- AI-assisted work must be reviewed, independently verified, and disclosed when required by the project specification.
- The final submitted commit hash must match the repository state included in the submission.