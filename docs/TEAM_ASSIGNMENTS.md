

\# Team Assignments — Clinic Appointment System Testing



\## 1. Objective



This document defines the responsibilities of each team member during the implementation and evaluation of the Clinic Appointment System testing project.



The work is divided into independent testing tasks to support parallel development and easier integration.



\## 2. Team Responsibilities



\### Member 1 — Booking and Appointment Retrieval Tests



\*\*Main responsibility:\*\* Test appointment creation and retrieval functionality.



Tasks:

\- Implement unit tests for `bookAppointment()`.

\- Test valid and invalid patient IDs.

\- Test valid and invalid doctor IDs.

\- Test booking appointments in the past.

\- Test unavailable doctors.

\- Test appointment conflicts.

\- Test the maximum of three active appointments per patient.

\- Test `getAppointment()`.

\- Test `getPatientAppointments()`.



Expected deliverables:

\- Booking test class.

\- Appointment retrieval test class.

\- Test cases and execution results.

\- Relevant screenshots or reports.



\### Member 2 — Confirmation, Cancellation and Rescheduling Tests



\*\*Main responsibility:\*\* Test appointment status changes and scheduling operations.



Tasks:

\- Test `confirmAppointment()`.

\- Test confirmation of appointments in invalid states.

\- Test `cancelAppointment()`.

\- Test cancellation time restrictions.

\- Test cancellation of completed or checked-in appointments.

\- Test `rescheduleAppointment()`.

\- Test rescheduling to past dates.

\- Test rescheduling conflicts.

\- Test rescheduling at the two-hour boundary.



Expected deliverables:

\- Confirmation test class.

\- Cancellation test class.

\- Rescheduling test class.

\- Test cases and execution results.



\### Member 3 — Check-in, Completion and Model Tests



\*\*Main responsibility:\*\* Test appointment attendance and completion functionality.



Tasks:

\- Test `checkIn()`.

\- Test check-in before the allowed time window.

\- Test check-in within the allowed time window.

\- Test check-in after the allowed time window.

\- Test check-in for appointments in invalid states.

\- Test `completeAppointment()`.

\- Test completion before the scheduled time.

\- Test completion of appointments that were not checked in.

\- Test appointment model and status behavior where applicable.



Expected deliverables:

\- Check-in test class.

\- Completion test class.

\- Model-related tests.

\- Test cases and execution results.



\### Member 4 — Mocking, Code Coverage and Integration



\*\*Main responsibility:\*\* Support test isolation, code coverage analysis and integration.



Tasks:

\- Implement Mockito-based tests where appropriate.

\- Mock repository dependencies.

\- Verify service interactions and repository calls.

\- Integrate test classes from other members.

\- Execute the complete test suite.

\- Generate JaCoCo reports.

\- Identify uncovered lines and branches.

\- Coordinate fixes for failing tests.



Expected deliverables:

\- Mockito test class or classes.

\- JaCoCo HTML report.

\- Coverage analysis.

\- Integration test execution evidence.



\### Member 5 — Mutation Testing, Performance Testing and Reporting



\*\*Main responsibility:\*\* Evaluate test effectiveness and organize final testing evidence.



Tasks:

\- Configure and execute PIT mutation testing.

\- Analyze killed, survived and uncovered mutants.

\- Identify weaknesses in the test suite.

\- Investigate performance testing using Apache JMeter.

\- Confirm the appropriate performance-testing interface with the instructor.

\- Maintain testing evidence and screenshots.

\- Contribute to the final testing report.



Expected deliverables:

\- PIT mutation testing report.

\- Mutation analysis.

\- Performance-testing documentation and evidence, where feasible.

\- Final testing report contributions.



\## 3. Coordination and Integration



All members must:



1\. Follow the existing application implementation and business rules.

2\. Use JUnit 5 for test implementation.

3\. Use a fixed `Clock` when testing date- and time-dependent behavior.

4\. Avoid modifying production code unless the team agrees that a change is necessary.

5\. Use descriptive test names.

6\. Commit work to separate branches.

7\. Run tests before submitting a pull request.

8\. Document any discovered defects.



\## 4. Shared Testing Standards



\- Test both valid and invalid inputs.

\- Include boundary-value test cases.

\- Verify expected exceptions and state changes.

\- Avoid dependence on the actual system clock.

\- Keep tests independent and repeatable.

\- Do not duplicate test responsibilities without coordination.



\## 5. Important Integration Notes



The application currently uses in-memory repositories and a console interface.



There is no confirmed REST API or HTTP endpoint in the supplied implementation. Therefore, JMeter performance testing must not assume an HTTP interface exists. The team should confirm the expected load-testing approach with the instructor before implementing it.



All test classes should remain under:



`src/test/java/`



The `tests/` directory is reserved for supplementary testing materials, scripts, or documentation unless the team agrees otherwise.



\## 6. Final Deliverables



The team should collectively provide:



\- Unit test implementation.

\- Integration testing results.

\- Mockito testing evidence.

\- JaCoCo code coverage report.

\- PIT mutation testing report.

\- Performance testing results or documented limitations.

\- Test case register.

\- Defect log.

\- Final testing report.

\- Screenshots and execution evidence.



