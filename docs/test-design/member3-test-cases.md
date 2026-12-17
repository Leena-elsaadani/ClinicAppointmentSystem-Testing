# Member 3 Test Cases

| ID | Scenario | Expected | Result |
|---|---|---|---|
| CHECK-01 | Check in 30 minutes before | CHECKED_IN | Pass |
| CHECK-02 | Check in 31 minutes before | Rejected | Pass |
| CHECK-03 | Check in at scheduled time | CHECKED_IN | Pass |
| CHECK-04 | Check in 15 minutes after | CHECKED_IN | Pass |
| CHECK-05 | Check in 16 minutes after | Rejected | Pass |
| CHECK-06 | Check in BOOKED appointment | Rejected | Pass |
| CHECK-07 | Check in CANCELLED or COMPLETED appointment | Rejected | Pass |
| CHECK-08 | Check in CHECKED_IN appointment | Rejected | Pass |
| COMP-01 | Complete at scheduled time | COMPLETED | Pass |
| COMP-02 | Complete after scheduled time | COMPLETED | Pass |
| COMP-03 | Complete before scheduled time | Rejected | Pass |
| COMP-04 | Complete BOOKED, CONFIRMED or CANCELLED appointment | Rejected | Pass |
| COMP-05 | Complete COMPLETED appointment | Rejected | Pass |
| MODEL-01 | Zero or negative IDs | Rejected | Pass |
| MODEL-02 | Null date | Rejected | Pass |
| MODEL-03 | isActive() for BOOKED, CONFIRMED, CHECKED_IN | true | Pass |
| MODEL-04 | isActive() for COMPLETED, CANCELLED | false | Pass |
| MODEL-05 | Valid appointment data | Saved, status BOOKED | Pass |

29 test runs, 29 passed, 0 failed. No defects found.
