# Member 2 appointment-management testing report

## Added test classes

- `AppointmentConfirmationTest.java` — 5 tests
- `AppointmentCancellationTest.java` — 6 tests
- `AppointmentReschedulingTest.java` — 10 tests

Total: **21 test methods**.

## Coverage of requested scenarios

- Confirmation: valid booking, already confirmed, cancelled, completed, and past appointments.
- Cancellation: more than two hours, exactly two hours, less than two hours, checked-in, completed, and already cancelled appointments.
- Rescheduling: valid change, exactly/less than two hours, past time, current time, unchanged time, patient conflict, doctor conflict, checked-in appointment, and null date.

All tests use independent in-memory repositories and a fixed UTC `Clock` at `2026-12-18T10:00:00Z`.

## Validation results

Tests were executed with both the VS Code JUnit test runner and Apache Maven 3.10.3. Maven was invoked with a workspace-local repository because the managed environment could not create lock files in the default user cache.

| Test class | Result |
| --- | --- |
| `AppointmentConfirmationTest` | 5 passed, 0 failed |
| `AppointmentCancellationTest` | 6 passed, 0 failed |
| `AppointmentReschedulingTest` | 10 passed, 0 failed |
| Complete discovered suite | 21 passed, 0 failed |

The Maven commands below all returned exit code 0:

```text
mvn -Dtest=AppointmentConfirmationTest test
mvn -Dtest=AppointmentCancellationTest test
mvn -Dtest=AppointmentReschedulingTest test
mvn clean test
```

The editor diagnostics report no errors in any of the three test classes.

## Environment and Git status

- Java 21 is installed and available.
- Apache Maven 3.10.3 is installed at `C:\Users\EG\tools\apache-maven-3.10.3`. `winget` has no Apache Maven package, so the official Apache archive was installed manually. The current managed shell may need to be restarted before the updated user PATH is visible.
- The project directory is not a Git repository (`git status` reports no `.git` directory). No `git init`, branch creation, commit, push, or remote changes were performed.

## Remaining actions

Install Maven or use the team’s standard Maven setup, then run the requested Maven commands. Connect this directory to the team repository only after confirming the correct remote and repository history; create `member2/appointment-management-tests` and commit the test files only after that confirmation.
