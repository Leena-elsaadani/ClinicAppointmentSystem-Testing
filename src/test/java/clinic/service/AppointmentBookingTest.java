package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 1 - tests for AppointmentService.bookAppointment().
 * Test IDs follow the team register (BOOK-01 ... BOOK-13).
 *
 * Seeded doctors (InMemoryDoctorRepository):
 *   1 Sara (available), 2 Omar (available), 3 Mariam (available), 4 Ali (UNAVAILABLE)
 */
class AppointmentBookingTest {

    // Fixed "now" so every date/time scenario is repeatable.
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 17, 10, 0);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private static final int DOCTOR_SARA = 1;
    private static final int DOCTOR_OMAR = 2;
    private static final int DOCTOR_MARIAM = 3;
    private static final int DOCTOR_ALI_UNAVAILABLE = 4;

    private static final LocalDateTime TOMORROW_10 = NOW.plusDays(1);

    private InMemoryAppointmentRepository appointments;
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        appointments = new InMemoryAppointmentRepository();
        service = new AppointmentService(
                appointments, new InMemoryDoctorRepository(), FIXED_CLOCK);
    }

    private int savedCount() {
        return appointments.findAll().size();
    }

    // ---------------------------------------------------------------- BOOK-01

    @Test
    @DisplayName("BOOK-01: valid booking creates a BOOKED appointment with correct fields")
    void bookAppointment_validRequest_createsBookedAppointment() {
        Appointment result = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        assertEquals(1, result.getId());
        assertEquals(10, result.getPatientId());
        assertEquals(DOCTOR_SARA, result.getDoctorId());
        assertEquals(TOMORROW_10, result.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, result.getStatus());

        assertEquals(1, savedCount());
        assertSame(result, appointments.findById(1));
    }

    @Test
    @DisplayName("BOOK-01b: consecutive bookings receive increasing IDs")
    void bookAppointment_multipleBookings_receiveIncreasingIds() {
        Appointment first = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);
        Appointment second = service.bookAppointment(11, DOCTOR_OMAR, TOMORROW_10);

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals(2, savedCount());
    }

    @Test
    @DisplayName("BOOK-01c: a rejected booking does not consume an appointment ID")
    void bookAppointment_rejectedBooking_doesNotConsumeId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_ALI_UNAVAILABLE, TOMORROW_10));

        Appointment result = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        assertEquals(1, result.getId());
    }

    // ---------------------------------------------------------------- BOOK-02

    @ParameterizedTest(name = "BOOK-02: patientId = {0} is rejected")
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void bookAppointment_nonPositivePatientId_isRejected(int patientId) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(patientId, DOCTOR_SARA, TOMORROW_10));

        assertEquals("Invalid booking information", ex.getMessage());
        assertEquals(0, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-03

    @ParameterizedTest(name = "BOOK-03: doctorId = {0} is rejected")
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void bookAppointment_nonPositiveDoctorId_isRejected(int doctorId) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, doctorId, TOMORROW_10));

        assertEquals("Invalid booking information", ex.getMessage());
        assertEquals(0, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-04

    @Test
    @DisplayName("BOOK-04: null date/time is rejected")
    void bookAppointment_nullDateTime_isRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_SARA, null));

        assertEquals("Invalid booking information", ex.getMessage());
        assertEquals(0, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-05

    @ParameterizedTest(name = "BOOK-05: unknown doctorId = {0} is rejected")
    @ValueSource(ints = {5, 99, Integer.MAX_VALUE})
    void bookAppointment_unknownDoctor_isRejected(int doctorId) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, doctorId, TOMORROW_10));

        assertEquals("Doctor does not exist", ex.getMessage());
        assertEquals(0, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-06

    @Test
    @DisplayName("BOOK-06: unavailable doctor (ID 4) is rejected")
    void bookAppointment_unavailableDoctor_isRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_ALI_UNAVAILABLE, TOMORROW_10));

        assertEquals("Doctor is currently unavailable", ex.getMessage());
        assertEquals(0, savedCount());
    }

    // ------------------------------------------------------- BOOK-07 / BOOK-08

    @Test
    @DisplayName("BOOK-07: appointment in the past is rejected")
    void bookAppointment_pastDateTime_isRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_SARA, NOW.minusMinutes(1)));

        assertEquals("Appointment must be in the future", ex.getMessage());
        assertEquals(0, savedCount());
    }

    @Test
    @DisplayName("BOOK-08: appointment exactly at 'now' is rejected (must be strictly after)")
    void bookAppointment_exactlyNow_isRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_SARA, NOW));

        assertEquals("Appointment must be in the future", ex.getMessage());
        assertEquals(0, savedCount());
    }

    @Test
    @DisplayName("BOOK-08b: appointment one minute after 'now' is accepted (boundary)")
    void bookAppointment_oneMinuteAfterNow_isAccepted() {
        Appointment result = service.bookAppointment(10, DOCTOR_SARA, NOW.plusMinutes(1));

        assertEquals(NOW.plusMinutes(1), result.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, result.getStatus());
        assertEquals(1, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-09

    @Test
    @DisplayName("BOOK-09: patient with two active appointments can book a third")
    void bookAppointment_thirdActiveAppointment_isAllowed() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(2));

        Appointment third = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(3));

        assertEquals(AppointmentStatus.BOOKED, third.getStatus());
        assertEquals(3, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-10

    @Test
    @DisplayName("BOOK-10: patient with three active appointments cannot book a fourth")
    void bookAppointment_fourthActiveAppointment_isRejected() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(2));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(3));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(4)));

        assertEquals("Maximum active appointments limit reached", ex.getMessage());
        assertEquals(3, savedCount());
    }

    @Test
    @DisplayName("BOOK-10b: the limit is per patient - another patient can still book")
    void bookAppointment_limitIsPerPatient() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(2));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(3));

        Appointment other = service.bookAppointment(20, DOCTOR_SARA, NOW.plusDays(4));

        assertEquals(20, other.getPatientId());
        assertEquals(4, savedCount());
    }

    @Test
    @DisplayName("BOOK-10c: a cancelled appointment no longer counts toward the limit")
    void bookAppointment_cancelledAppointmentFreesALimitSlot() {
        Appointment first = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(2));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(3));

        service.cancelAppointment(first.getId());

        Appointment fourth = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(4));

        assertEquals(AppointmentStatus.BOOKED, fourth.getStatus());
        assertEquals(4, savedCount());
    }

    @ParameterizedTest(name = "BOOK-10d: a {0} appointment counts toward the limit")
    @EnumSource(value = AppointmentStatus.class,
            names = {"BOOKED", "CONFIRMED", "CHECKED_IN"})
    void bookAppointment_activeStatusesCountTowardLimit(AppointmentStatus status) {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(2));
        Appointment third = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(3));
        third.setStatus(status);

        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(4)));
        assertEquals(3, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-11

    @Test
    @DisplayName("BOOK-11: same doctor at the same exact time is rejected")
    void bookAppointment_doctorConflict_isRejected() {
        service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(11, DOCTOR_SARA, TOMORROW_10));

        assertEquals("Doctor already has an appointment at this time", ex.getMessage());
        assertEquals(1, savedCount());
    }

    @Test
    @DisplayName("BOOK-11b: same doctor at a different time is accepted")
    void bookAppointment_sameDoctorDifferentTime_isAccepted() {
        service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        Appointment second =
                service.bookAppointment(11, DOCTOR_SARA, TOMORROW_10.plusMinutes(30));

        assertEquals(2, second.getId());
        assertEquals(2, savedCount());
    }

    @Test
    @DisplayName("BOOK-11c: different doctor at the same time is accepted")
    void bookAppointment_differentDoctorSameTime_isAccepted() {
        service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        Appointment second = service.bookAppointment(11, DOCTOR_OMAR, TOMORROW_10);

        assertEquals(DOCTOR_OMAR, second.getDoctorId());
        assertEquals(2, savedCount());
    }

    @ParameterizedTest(name = "BOOK-11d: a {0} appointment still blocks the doctor's slot")
    @EnumSource(value = AppointmentStatus.class,
            names = {"BOOKED", "CONFIRMED", "CHECKED_IN"})
    void bookAppointment_activeStatusesBlockDoctorSlot(AppointmentStatus status) {
        Appointment existing = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);
        existing.setStatus(status);

        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(11, DOCTOR_SARA, TOMORROW_10));
        assertEquals(1, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-12

    @Test
    @DisplayName("BOOK-12: same patient at the same time with a different doctor is rejected")
    void bookAppointment_patientConflict_isRejected() {
        service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_OMAR, TOMORROW_10));

        assertEquals("Patient already has another appointment at this time", ex.getMessage());
        assertEquals(1, savedCount());
    }

    @Test
    @DisplayName("BOOK-12b: same patient at a different time with a different doctor is accepted")
    void bookAppointment_samePatientDifferentTime_isAccepted() {
        service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);

        Appointment second =
                service.bookAppointment(10, DOCTOR_OMAR, TOMORROW_10.plusHours(1));

        assertEquals(2, second.getId());
        assertEquals(2, savedCount());
    }

    @ParameterizedTest(name = "BOOK-12c: a {0} appointment still blocks the patient's slot")
    @EnumSource(value = AppointmentStatus.class,
            names = {"BOOKED", "CONFIRMED", "CHECKED_IN"})
    void bookAppointment_activeStatusesBlockPatientSlot(AppointmentStatus status) {
        Appointment existing = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);
        existing.setStatus(status);

        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, DOCTOR_MARIAM, TOMORROW_10));
        assertEquals(1, savedCount());
    }

    // ---------------------------------------------------------------- BOOK-13

    @ParameterizedTest(name = "BOOK-13: a {0} appointment does not block the doctor's slot")
    @EnumSource(value = AppointmentStatus.class, names = {"CANCELLED", "COMPLETED"})
    void bookAppointment_inactiveAppointmentDoesNotBlockDoctorSlot(AppointmentStatus status) {
        Appointment old = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);
        old.setStatus(status);

        Appointment result = service.bookAppointment(11, DOCTOR_SARA, TOMORROW_10);

        assertEquals(AppointmentStatus.BOOKED, result.getStatus());
        assertEquals(11, result.getPatientId());
        assertEquals(2, savedCount());
    }

    @ParameterizedTest(name = "BOOK-13b: a {0} appointment does not block the patient's slot")
    @EnumSource(value = AppointmentStatus.class, names = {"CANCELLED", "COMPLETED"})
    void bookAppointment_inactiveAppointmentDoesNotBlockPatientSlot(AppointmentStatus status) {
        Appointment old = service.bookAppointment(10, DOCTOR_SARA, TOMORROW_10);
        old.setStatus(status);

        Appointment result = service.bookAppointment(10, DOCTOR_OMAR, TOMORROW_10);

        assertEquals(AppointmentStatus.BOOKED, result.getStatus());
        assertEquals(DOCTOR_OMAR, result.getDoctorId());
        assertEquals(2, savedCount());
    }
}
