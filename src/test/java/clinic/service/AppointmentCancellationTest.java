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

class AppointmentCancellationTest {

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
    void cancelAppointment_succeedsWhenMoreThanTwoHoursRemain() {
        Appointment appointment = saveAppointment(NOW.plusHours(2).plusMinutes(1));

        appointmentService.cancelAppointment(appointment.getId());

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
    }

    @Test
    void cancelAppointment_succeedsExactlyAtTwoHourDeadline() {
        Appointment appointment = saveAppointment(NOW.plusHours(2));

        appointmentService.cancelAppointment(appointment.getId());

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
    }

    @Test
    void cancelAppointment_rejectsWhenLessThanTwoHoursRemain() {
        Appointment appointment = saveAppointment(NOW.plusHours(1).plusMinutes(59));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(appointment.getId()));
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    @Test
    void cancelAppointment_rejectsCheckedInAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        appointment.setStatus(AppointmentStatus.CHECKED_IN);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(appointment.getId()));
    }

    @Test
    void cancelAppointment_rejectsCompletedAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        appointment.setStatus(AppointmentStatus.COMPLETED);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(appointment.getId()));
    }

    @Test
    void cancelAppointment_rejectsAlreadyCancelledAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(3));
        appointment.setStatus(AppointmentStatus.CANCELLED);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.cancelAppointment(appointment.getId()));
    }

    private Appointment saveAppointment(LocalDateTime dateTime) {
        Appointment appointment = new Appointment(
                appointmentRepository.generateId(), 1, 1, dateTime);
        appointmentRepository.save(appointment);
        return appointment;
    }
}
