package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppointmentReschedulingTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 18, 10, 0);

    private InMemoryAppointmentRepository appointmentRepository;
    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        appointmentRepository = new InMemoryAppointmentRepository();
        appointmentService = new AppointmentService(
                appointmentRepository,
                new InMemoryDoctorRepository(),
                Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void rescheduleAppointment_changesAppointmentTime() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        LocalDateTime newDateTime = NOW.plusHours(5);

        appointmentService.rescheduleAppointment(appointment.getId(), newDateTime);

        assertEquals(newDateTime, appointment.getDateTime());
    }

    @Test
    void rescheduleAppointment_isAllowedExactlyAtTwoHourDeadline() {
        Appointment appointment = saveAppointment(NOW.plusHours(2));
        LocalDateTime newDateTime = NOW.plusHours(5);

        appointmentService.rescheduleAppointment(appointment.getId(), newDateTime);

        assertEquals(newDateTime, appointment.getDateTime());
    }

    @Test
    void rescheduleAppointment_rejectsWhenLessThanTwoHoursRemain() {
        Appointment appointment = saveAppointment(NOW.plusHours(1).plusMinutes(59));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(
                        appointment.getId(), NOW.plusHours(5)));
    }

    @Test
    void rescheduleAppointment_rejectsNewTimeInThePast() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(
                        appointment.getId(), NOW.minusMinutes(1)));
    }

    @Test
    void rescheduleAppointment_rejectsNewTimeEqualToCurrentTime() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(appointment.getId(), NOW));
    }

    @Test
    void rescheduleAppointment_rejectsSameExistingAppointmentTime() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(
                        appointment.getId(), appointment.getDateTime()));
    }

    @Test
    void rescheduleAppointment_rejectsPatientTimeConflict() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        saveAppointment(2, 1, 2, NOW.plusHours(5));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(
                        appointment.getId(), NOW.plusHours(5)));
    }

    @Test
    void rescheduleAppointment_rejectsDoctorTimeConflict() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        saveAppointment(2, 2, 1, NOW.plusHours(5));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(
                        appointment.getId(), NOW.plusHours(5)));
    }

    @Test
    void rescheduleAppointment_rejectsCheckedInAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        appointment.setStatus(AppointmentStatus.CHECKED_IN);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(
                        appointment.getId(), NOW.plusHours(5)));
    }

    @Test
    void rescheduleAppointment_rejectsNullNewDate() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.rescheduleAppointment(appointment.getId(), null));
    }

    private Appointment saveAppointment(LocalDateTime dateTime) {
        return saveAppointment(1, 1, 1, dateTime);
    }

    private Appointment saveAppointment(int id, int patientId, int doctorId,
                                        LocalDateTime dateTime) {
        Appointment appointment = new Appointment(id, patientId, doctorId, dateTime);
        appointmentRepository.save(appointment);
        return appointment;
    }
}
