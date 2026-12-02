# AGENTS.md

## 1. Project Overview

This repository contains **The Halls of 7800**, a Java application developed as part of COSC 442.

The purpose of this project is to assess, improve, and maintain the quality of an existing software system.

Development should prioritize:
- Correctness and reliability.
- Maintainability and readability.
- Comprehensive test coverage.
- Regression prevention.
- Meaningful software quality improvements.

Do not prioritize simply increasing the amount of code or the number of changes.

## 2. Technology Stack

- Java 17
- Apache Maven
- JUnit 5
- Maven Wrapper
- GitHub Actions
- VS Code

Additional quality tools may include:
- JaCoCo for code coverage.
- PIT for mutation testing.
- SpotBugs for static analysis.

Use the existing project dependencies and configurations whenever possible. Do not introduce new dependencies without a clear justification.

## 3. Project Structure

Before making changes, inspect the existing repository structure.

Important project resources include:

- `src/main/java/` - Application source code.
- `src/test/java/` - Automated tests.
- `src/main/resources/` - Application resources, if present.
- `pom.xml` - Maven configuration and dependencies.
- `BUGS.md` - Reported beta-user problems.
- `FEATURES.md` - Product-owner feature requests.
- `README.md` - Project setup and execution instructions.
- `.github/workflows/` - GitHub Actions workflows.

Use the existing architecture and coding conventions. Avoid unnecessary restructuring.

## 4. Development Workflow

Before implementing changes:

1. Read the relevant documentation.
2. Inspect the affected classes and their dependencies.
3. Understand the existing behavior.
4. Identify potential impacts on other components.
5. Reproduce reported defects when applicable.

Use the Maven Wrapper rather than requiring a separately installed Maven version.

Common commands:

```bash
# Clean and compile
./mvnw clean compile

# Run automated tests
./mvnw test

# Run the complete verification lifecycle
./mvnw verify
```

On Windows, use `mvnw.cmd` instead.

Refer to README.md and pom.xml for the project's actual build and execution requirements.

## 5. Coding Standards

When modifying Java code:

- Follow standard Java naming conventions.
- Use descriptive class, method, and variable names.
- Keep methods focused on a single responsibility.
- Avoid unnecessary code duplication.
- Prefer simple, readable implementations over unnecessary abstractions.
- Handle exceptions appropriately.
- Avoid introducing unnecessary global state.
- Preserve existing application behavior unless a change is explicitly required.

Do not rewrite entire classes when a smaller targeted change is sufficient.

Do not remove existing functionality simply to simplify implementation.

## 6. Testing Requirements

Testing is a major priority for this project.

When implementing a defect correction or feature:

1. Understand the expected behavior.
2. Identify relevant input conditions.
3. Consider normal, invalid, and boundary inputs.
4. Write appropriate automated tests.
5. Verify that the tests fail when appropriate before implementing a correction.
6. Run the relevant tests after implementation.
7. Run the full regression test suite.

Use JUnit 5 and follow the existing testing conventions.

Where appropriate, consider:

- Structural testing.
- Input-space testing.
- Boundary-value testing.
- Combinatorial testing.
- Regression testing.
- Mutation testing.

Tests should verify observable behavior rather than simply executing lines of code.

Do not:
- Delete failing tests to make the build pass.
- Weaken assertions to accommodate incorrect behavior.
- Modify tests solely to improve coverage metrics.
- Claim functionality works without verifying it.

## 7. Software Quality and Analysis

Software quality improvements should be supported by measurable evidence.

When working with quality tools:

- Compare results against the established baseline.
- Investigate significant static-analysis findings.
- Examine uncovered code and important execution paths.
- Investigate surviving mutation operators.
- Identify areas of complexity and poor maintainability.
- Prioritize meaningful improvements over metric manipulation.

When appropriate, document:
- The original issue or weakness.
- The proposed improvement.
- The implementation.
- The verification performed.
- Any remaining limitations or risks.

Do not assume that higher code coverage automatically means better testing.

Do not suppress static-analysis warnings without understanding and justifying the decision.

## 8. Git and Collaboration Workflow

Use GitHub Issues to organize significant engineering work.

- Reference relevant Issues when implementing changes.
- Use descriptive commit messages.
- Keep commits focused on logical changes.
- Use branches for substantial or isolated changes when appropriate.
- Do not close Issues until the associated work has been verified.
- Preserve meaningful repository history.

Do not push changes, merge pull requests, or modify repository settings without explicit authorization.

## 9. AI Agent Responsibilities

AI agents are expected to assist with investigation, implementation, testing, and quality analysis.

However, all changes must remain understandable and verifiable.

Before modifying code:

- Explain the intended change when the task is ambiguous.
- Inspect relevant existing implementations.
- Avoid assumptions about undocumented behavior.

After modifying code:

- Summarize the changes.
- Identify affected files.
- Report tests and quality tools executed.
- Report any failures or warnings.
- Identify functionality that still requires manual verification.

Never claim a test passed if it was not executed successfully.

Never fabricate test results, coverage measurements, or quality improvements.

Prefer small, reviewable changes over large, unrelated modifications.

The developer remains responsible for reviewing and approving all changes before they are committed.

# 10. When Fixing Bugs

AI agents are to follow the criteria

- Read the relevant bug report in BUGS.md
- Trace affected code
- Inspect existing tests
- Explain the suspected defect
- Propose a correction
- Implement and test the correction

# 11. Quality Engineering Workflow

Follow [QUALITY_WORKFLOW.md](QUALITY_WORKFLOW.md) for issue organization and validation.

For every engineering change:

1. Record or update the relevant GitHub Issue before substantial work.
2. Keep changes focused on that Issue and link the Issue in commit or pull-request text.
3. Add or update tests for defect fixes and feature behavior.
4. Run `./mvnw test` and the smallest relevant quality tools for the change.
5. Run `./mvnw verify` before completing substantial work.
6. Update [BASELINE.md](BASELINE.md) when baseline coverage or test totals change.
7. Report executed commands, quality findings, and any remaining manual verification.

CI runs unit tests, JaCoCo coverage checks with the 30% instruction / 20% branch floors, SpotBugs,
and focused PIT mutation analysis on pushes and pull requests. Quality reports are retained as
GitHub Actions artifacts. Do not remove or weaken checks merely to make a build succeed.