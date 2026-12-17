package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppointmentCheckInTest {

    private static final LocalDateTime SCHEDULED = LocalDateTime.of(2026, 12, 18, 10, 0);

    private final Appointment appointment = new Appointment(1, 101, 1, SCHEDULED);

    private AppointmentService serviceAt(LocalDateTime now) {
        InMemoryAppointmentRepository repository = new InMemoryAppointmentRepository();
        repository.save(appointment);
        Clock clock = Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new AppointmentService(repository, new InMemoryDoctorRepository(), clock);
    }

    @ParameterizedTest
    @ValueSource(ints = {-30, 0, 15})
    void checkIn_InsideWindow_ShouldCheckIn(int minutes) {
        appointment.setStatus(AppointmentStatus.CONFIRMED);

        serviceAt(SCHEDULED.plusMinutes(minutes)).checkIn(1);

        assertEquals(AppointmentStatus.CHECKED_IN, appointment.getStatus());
    }

    @ParameterizedTest
    @ValueSource(ints = {-31, 16})
    void checkIn_OutsideWindow_ShouldBeRejected(int minutes) {
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        AppointmentService service = serviceAt(SCHEDULED.plusMinutes(minutes));

        assertThrows(IllegalArgumentException.class, () -> service.checkIn(1));
        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
    }

    @ParameterizedTest
    @EnumSource(names = {"BOOKED", "CHECKED_IN", "COMPLETED", "CANCELLED"})
    void checkIn_WrongStatus_ShouldBeRejected(AppointmentStatus status) {
        appointment.setStatus(status);
        AppointmentService service = serviceAt(SCHEDULED);

        assertThrows(IllegalArgumentException.class, () -> service.checkIn(1));
        assertEquals(status, appointment.getStatus());
    }
}
