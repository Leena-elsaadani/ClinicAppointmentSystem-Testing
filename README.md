

\# Clinic Appointment System — Software Testing Project



\## 1. Project Overview



This repository contains the testing implementation for the Clinic Appointment System, developed as part of the Software Testing course.



The project focuses on evaluating the correctness, reliability, and quality of the system through different software testing techniques.



The application is a Java-based console application that manages clinic appointments.



\## 2. System Features



The system supports the following operations:



\- Book an appointment

\- Retrieve an appointment by ID

\- View a patient's appointments

\- Confirm an appointment

\- Cancel an appointment

\- Reschedule an appointment

\- Check in a patient

\- Complete an appointment



\## 3. Technologies and Tools



| Technology | Purpose |

|---|---|

| Java | Application implementation |

| Maven | Build and dependency management |

| JUnit 5 | Unit testing |

| Mockito | Mocking dependencies |

| JaCoCo | Code coverage measurement |

| PIT | Mutation testing |

| Apache JMeter | Performance testing investigation |



\## 4. Project Structure



```text

ClinicAppointmentSystem-Testing/

├── src/

│   ├── main/

│   │   └── java/

│   └── test/

│       └── java/

├── tests/

│   ├── unit/

│   └── integration/

├── docs/

│   ├── test-planning/

│   ├── test-design/

│   ├── reports/

│   └── evidence/

├── evidence/

│   ├── junit/

│   ├── jacoco/

│   ├── pit/

│   ├── jmeter/

│   └── screenshots/

├── .gitignore

└── pom.xml

```



\## 5. Prerequisites



Install the following:



\- Java Development Kit (JDK 17 or later)

\- Apache Maven 3.9.x

\- Git

\- An IDE such as IntelliJ IDEA



The Maven compiler is configured to target Java 17.



\## 6. Setup Instructions



Clone the repository:



```bash

git clone https://github.com/Leena-elsaadani/ClinicAppointmentSystem-Testing.git

```



Navigate to the project directory:



```bash

cd ClinicAppointmentSystem-Testing

```



\## 7. Running the Tests



Run all tests:



```bash

mvn clean test

```



Generate the JaCoCo coverage report:



```bash

mvn test jacoco:report

```



The JaCoCo HTML report is generated at:



```text

target/site/jacoco/index.html

```



Run PIT mutation testing:



```bash

mvn org.pitest:pitest-maven:mutationCoverage

```



PIT reports are generated under:



```text

target/pit-reports/

```



Note: Test reports and evidence will be updated as the team implements and executes the test cases.



\## 8. Team Collaboration



Team members should:



1\. Work on their assigned testing tasks.

2\. Create a separate Git branch for their work.

3\. Implement and execute the assigned tests.

4\. Record test cases and results in the project documentation.

5\. Save relevant evidence in the appropriate evidence folder.

6\. Commit and push their changes.

7\. Merge changes into the main branch through a pull request.



\## 9. Documentation



Project documentation will be maintained under the `docs/` directory.



This includes:



\- Testing strategy

\- Test plan

\- Test case register

\- Team assignments

\- Defect log

\- Test execution reports

\- Final project report



\## 10. Repository



GitHub Repository:



https://github.com/Leena-elsaadani/ClinicAppointmentSystem-Testing



