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

class AppointmentConfirmationTest {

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
    void confirmAppointment_changesBookedAppointmentToConfirmed() {
        Appointment appointment = saveAppointment(NOW.plusHours(1));

        appointmentService.confirmAppointment(appointment.getId());

        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
    }

    @Test
    void confirmAppointment_rejectsAlreadyConfirmedAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(1));
        appointment.setStatus(AppointmentStatus.CONFIRMED);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.confirmAppointment(appointment.getId()));
        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
    }

    @Test
    void confirmAppointment_rejectsCancelledAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(1));
        appointment.setStatus(AppointmentStatus.CANCELLED);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.confirmAppointment(appointment.getId()));
    }

    @Test
    void confirmAppointment_rejectsCompletedAppointment() {
        Appointment appointment = saveAppointment(NOW.plusHours(1));
        appointment.setStatus(AppointmentStatus.COMPLETED);

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.confirmAppointment(appointment.getId()));
    }

    @Test
    void confirmAppointment_rejectsBookedAppointmentInThePast() {
        Appointment appointment = saveAppointment(NOW.minusMinutes(1));

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.confirmAppointment(appointment.getId()));
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    private Appointment saveAppointment(LocalDateTime dateTime) {
        Appointment appointment = new Appointment(
                appointmentRepository.generateId(), 1, 1, dateTime);
        appointmentRepository.save(appointment);
        return appointment;
    }
}
