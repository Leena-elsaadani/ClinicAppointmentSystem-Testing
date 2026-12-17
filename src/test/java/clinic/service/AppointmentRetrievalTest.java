package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 1 - tests for AppointmentService.getAppointment() and
 * AppointmentService.getPatientAppointments().
 * Test IDs follow the team register (GET-01 ... GET-05).
 *
 * Behaviour confirmed from source: a missing appointment is signalled with an
 * IllegalArgumentException ("Appointment not found"), NOT with null/Optional.
 */
class AppointmentRetrievalTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 17, 10, 0);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private static final int DOCTOR_SARA = 1;
    private static final int DOCTOR_OMAR = 2;

    private InMemoryAppointmentRepository appointments;
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        appointments = new InMemoryAppointmentRepository();
        service = new AppointmentService(
                appointments, new InMemoryDoctorRepository(), FIXED_CLOCK);
    }

    // ---------------------------------------------------------------- GET-01

    @Test
    @DisplayName("GET-01: existing appointment is returned with the correct data")
    void getAppointment_existingId_returnsCorrectAppointment() {
        LocalDateTime time = NOW.plusDays(1);
        Appointment booked = service.bookAppointment(10, DOCTOR_SARA, time);

        Appointment result = service.getAppointment(booked.getId());

        assertSame(booked, result);
        assertEquals(10, result.getPatientId());
        assertEquals(DOCTOR_SARA, result.getDoctorId());
        assertEquals(time, result.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, result.getStatus());
    }

    @Test
    @DisplayName("GET-01b: with several appointments, the requested one is returned")
    void getAppointment_severalExist_returnsTheRequestedOne() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        Appointment second = service.bookAppointment(11, DOCTOR_OMAR, NOW.plusDays(2));
        service.bookAppointment(12, DOCTOR_SARA, NOW.plusDays(3));

        Appointment result = service.getAppointment(second.getId());

        assertEquals(2, result.getId());
        assertEquals(11, result.getPatientId());
        assertEquals(DOCTOR_OMAR, result.getDoctorId());
    }

    @Test
    @DisplayName("GET-01c: a cancelled appointment can still be retrieved")
    void getAppointment_cancelledAppointment_isStillReturned() {
        Appointment booked = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.cancelAppointment(booked.getId());

        Appointment result = service.getAppointment(booked.getId());

        assertEquals(AppointmentStatus.CANCELLED, result.getStatus());
    }

    // ---------------------------------------------------------------- GET-02

    @ParameterizedTest(name = "GET-02: appointment ID {0} is rejected")
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void getAppointment_nonPositiveId_isRejected(int appointmentId) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getAppointment(appointmentId));

        assertEquals("Invalid appointment ID", ex.getMessage());
    }

    // ---------------------------------------------------------------- GET-03

    @Test
    @DisplayName("GET-03: unknown positive ID on an empty repository -> 'Appointment not found'")
    void getAppointment_unknownIdOnEmptyRepository_isRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getAppointment(999));

        assertEquals("Appointment not found", ex.getMessage());
    }

    @Test
    @DisplayName("GET-03b: unknown positive ID when other appointments exist -> 'Appointment not found'")
    void getAppointment_unknownIdWithOtherAppointments_isRejected() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getAppointment(2));

        assertEquals("Appointment not found", ex.getMessage());
    }

    // ---------------------------------------------------------------- GET-04

    @Test
    @DisplayName("GET-04: returns only the appointments that belong to the patient")
    void getPatientAppointments_returnsOnlyThatPatientsAppointments() {
        Appointment p10a = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.bookAppointment(20, DOCTOR_SARA, NOW.plusDays(2));
        Appointment p10b = service.bookAppointment(10, DOCTOR_OMAR, NOW.plusDays(3));
        service.bookAppointment(30, DOCTOR_OMAR, NOW.plusDays(4));

        List<Appointment> result = service.getPatientAppointments(10);

        assertEquals(2, result.size());
        assertTrue(result.contains(p10a));
        assertTrue(result.contains(p10b));
        assertTrue(result.stream().allMatch(a -> a.getPatientId() == 10));
    }

    @Test
    @DisplayName("GET-04b: another patient's list does not include patient 10's appointments")
    void getPatientAppointments_listsAreIsolatedBetweenPatients() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        Appointment other = service.bookAppointment(20, DOCTOR_SARA, NOW.plusDays(2));

        List<Appointment> result = service.getPatientAppointments(20);

        assertEquals(1, result.size());
        assertSame(other, result.get(0));
    }

    @Test
    @DisplayName("GET-04c: cancelled appointments are included in the patient's history")
    void getPatientAppointments_includesCancelledAppointments() {
        Appointment booked = service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));
        service.cancelAppointment(booked.getId());

        List<Appointment> result = service.getPatientAppointments(10);

        assertEquals(1, result.size());
        assertEquals(AppointmentStatus.CANCELLED, result.get(0).getStatus());
    }

    @Test
    @DisplayName("GET-04d: a valid patient with no appointments gets an empty list (not null)")
    void getPatientAppointments_patientWithNoAppointments_returnsEmptyList() {
        service.bookAppointment(10, DOCTOR_SARA, NOW.plusDays(1));

        List<Appointment> result = service.getPatientAppointments(99);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("GET-04e: empty repository returns an empty list")
    void getPatientAppointments_emptyRepository_returnsEmptyList() {
        List<Appointment> result = service.getPatientAppointments(10);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ---------------------------------------------------------------- GET-05

    @ParameterizedTest(name = "GET-05: patient ID {0} is rejected")
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void getPatientAppointments_nonPositivePatientId_isRejected(int patientId) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getPatientAppointments(patientId));

        assertEquals("Invalid patient ID", ex.getMessage());
    }
}
