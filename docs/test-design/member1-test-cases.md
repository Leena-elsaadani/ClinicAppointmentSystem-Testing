# Member 1 – Booking and Appointment Retrieval Test Cases

| Test Case ID | Test Scenario | Expected Result | Status |
|---|---|---|---|
| BOOK-01 | Book an appointment with valid patient and doctor IDs | Appointment is created successfully | Pass |
| BOOK-02 | Book an appointment with an invalid patient ID | Booking is rejected | Pass |
| BOOK-03 | Book an appointment with an invalid doctor ID | Booking is rejected | Pass |
| BOOK-04 | Book an appointment for a past date | Booking is rejected | Pass |
| BOOK-05 | Book an appointment with an unavailable doctor | Booking is rejected | Pass |
| BOOK-06 | Book an appointment that conflicts with the doctor's schedule | Booking is rejected | Pass |
| BOOK-07 | Book an appointment that conflicts with the patient's schedule | Booking is rejected | Pass |
| BOOK-08 | Book more than three active appointments for one patient | Additional booking is rejected | Pass |
| GET-01 | Retrieve an existing appointment by its ID | Correct appointment is returned | Pass |
| GET-02 | Retrieve an appointment using a non-existing ID | Appointment is not found | Pass |
| GET-03 | Retrieve appointments belonging to an existing patient | Patient's appointments are returned | Pass |
| GET-04 | Retrieve appointments for a patient with no appointments | Empty result is returned | Pass |

55 test runs passed, with 0 failures and 0 errors.