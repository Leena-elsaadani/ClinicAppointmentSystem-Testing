package clinic.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentTest {

    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 18, 10, 0);

    @Test
    void constructor_ValidData_ShouldCreateBookedAppointment() {
        Appointment appointment = new Appointment(1, 101, 2, DATE);

        assertEquals(1, appointment.getId());
        assertEquals(101, appointment.getPatientId());
        assertEquals(2, appointment.getDoctorId());
        assertEquals(DATE, appointment.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
    }

    @ParameterizedTest
    @CsvSource({"0,1,1", "-1,1,1", "1,0,1", "1,-1,1", "1,1,0", "1,1,-1"})
    void constructor_InvalidId_ShouldThrow(int id, int patientId, int doctorId) {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(id, patientId, doctorId, DATE));
    }

    @Test
    void constructor_NullDate_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Appointment(1, 1, 1, null));
    }

    @ParameterizedTest
    @EnumSource(names = {"BOOKED", "CONFIRMED", "CHECKED_IN"})
    void isActive_ActiveStatus_ShouldReturnTrue(AppointmentStatus status) {
        Appointment appointment = new Appointment(1, 1, 1, DATE);
        appointment.setStatus(status);

        assertTrue(appointment.isActive());
    }

    @ParameterizedTest
    @EnumSource(names = {"COMPLETED", "CANCELLED"})
    void isActive_InactiveStatus_ShouldReturnFalse(AppointmentStatus status) {
        Appointment appointment = new Appointment(1, 1, 1, DATE);
        appointment.setStatus(status);

        assertFalse(appointment.isActive());
    }
}
