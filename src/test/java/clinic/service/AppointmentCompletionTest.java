package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppointmentCompletionTest {

    private static final LocalDateTime SCHEDULED = LocalDateTime.of(2026, 12, 18, 10, 0);

    private final Appointment appointment = new Appointment(1, 101, 1, SCHEDULED);

    private AppointmentService serviceAt(LocalDateTime now) {
        InMemoryAppointmentRepository repository = new InMemoryAppointmentRepository();
        repository.save(appointment);
        Clock clock = Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new AppointmentService(repository, new InMemoryDoctorRepository(), clock);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 30})
    void complete_AtOrAfterScheduledTime_ShouldComplete(int minutes) {
        appointment.setStatus(AppointmentStatus.CHECKED_IN);

        serviceAt(SCHEDULED.plusMinutes(minutes)).completeAppointment(1);

        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
    }

    @Test
    void complete_BeforeScheduledTime_ShouldBeRejected() {
        appointment.setStatus(AppointmentStatus.CHECKED_IN);
        AppointmentService service = serviceAt(SCHEDULED.minusMinutes(1));

        assertThrows(IllegalArgumentException.class, () -> service.completeAppointment(1));
        assertEquals(AppointmentStatus.CHECKED_IN, appointment.getStatus());
    }

    @ParameterizedTest
    @EnumSource(names = {"BOOKED", "CONFIRMED", "COMPLETED", "CANCELLED"})
    void complete_WrongStatus_ShouldBeRejected(AppointmentStatus status) {
        appointment.setStatus(status);
        AppointmentService service = serviceAt(SCHEDULED);

        assertThrows(IllegalArgumentException.class, () -> service.completeAppointment(1));
        assertEquals(status, appointment.getStatus());
    }
}
