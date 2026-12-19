package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.model.Doctor;
import clinic.repository.AppointmentRepository;
import clinic.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceMockitoTest {

    private static final LocalDateTime NOW =
            LocalDateTime.of(2026, 12, 17, 10, 0);

    private static final Clock FIXED_CLOCK =
            Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    private static final LocalDateTime FUTURE_DATE =
            NOW.plusDays(1);

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    private AppointmentService service;

    @BeforeEach
    void setUp() {
        service = new AppointmentService(
                appointmentRepository,
                doctorRepository,
                FIXED_CLOCK
        );
    }

    @Test
    @DisplayName("Mockito: successful booking saves the generated appointment")
    void bookAppointment_validRequest_savesAppointment() {

        // Arrange: configure the mocked dependencies.
        Doctor doctor = new Doctor(1, "Sara", "Cardiology", true);

        when(doctorRepository.findById(1)).thenReturn(doctor);
        when(appointmentRepository.findAll()).thenReturn(List.of());
        when(appointmentRepository.generateId()).thenReturn(42);

        // Act: call the real service.
        Appointment result =
                service.bookAppointment(10, 1, FUTURE_DATE);

        // Assert: verify the returned appointment.
        assertEquals(42, result.getId());
        assertEquals(10, result.getPatientId());
        assertEquals(1, result.getDoctorId());
        assertEquals(FUTURE_DATE, result.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, result.getStatus());

        // Verify that the repository received the correct appointment.
        ArgumentCaptor<Appointment> captor =
                ArgumentCaptor.forClass(Appointment.class);

        verify(appointmentRepository).save(captor.capture());

        Appointment savedAppointment = captor.getValue();

        assertEquals(42, savedAppointment.getId());
        assertEquals(10, savedAppointment.getPatientId());
        assertEquals(AppointmentStatus.BOOKED, savedAppointment.getStatus());

        verify(doctorRepository).findById(1);
        verify(appointmentRepository).generateId();
    }

    @Test
    @DisplayName("Mockito: booking is rejected when the doctor does not exist")
    void bookAppointment_unknownDoctor_doesNotSaveAppointment() {

        // Arrange
        when(doctorRepository.findById(99)).thenReturn(null);

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.bookAppointment(10, 99, FUTURE_DATE)
        );

        assertEquals("Doctor does not exist", exception.getMessage());

        verify(doctorRepository).findById(99);
        verifyNoInteractions(appointmentRepository);
    }

    @Test
    @DisplayName("Mockito: booking is rejected when the doctor is unavailable")
    void bookAppointment_unavailableDoctor_doesNotSaveAppointment() {

        // Arrange
        Doctor unavailableDoctor =
                new Doctor(4, "Ali", "Dermatology", false);

        when(doctorRepository.findById(4))
                .thenReturn(unavailableDoctor);

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.bookAppointment(10, 4, FUTURE_DATE)
        );

        assertEquals(
                "Doctor is currently unavailable",
                exception.getMessage()
        );

        verify(doctorRepository).findById(4);
        verifyNoInteractions(appointmentRepository);
    }

    @Test
    @DisplayName("Mockito: invalid booking input does not access repositories")
    void bookAppointment_invalidPatientId_doesNotAccessRepositories() {

        // Act and Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.bookAppointment(0, 1, FUTURE_DATE)
        );

        assertEquals(
                "Invalid booking information",
                exception.getMessage()
        );

        verifyNoInteractions(appointmentRepository, doctorRepository);
    }

    @Test
    @DisplayName("Mockito: retrieving an appointment uses the repository")
    void getAppointment_existingId_returnsAppointment() {

        // Arrange
        Appointment expected =
                new Appointment(15, 10, 1, FUTURE_DATE);

        when(appointmentRepository.findById(15))
                .thenReturn(expected);

        // Act
        Appointment result = service.getAppointment(15);

        // Assert
        assertSame(expected, result);

        verify(appointmentRepository).findById(15);
        verifyNoInteractions(doctorRepository);
    }

    @Test
    @DisplayName("Mockito: retrieving patient appointments returns matching records")
    void getPatientAppointments_returnsOnlyMatchingPatientAppointments() {

        // Arrange
        Appointment first =
                new Appointment(1, 10, 1, FUTURE_DATE);

        Appointment second =
                new Appointment(2, 20, 2, FUTURE_DATE.plusDays(1));

        Appointment third =
                new Appointment(3, 10, 3, FUTURE_DATE.plusDays(2));

        when(appointmentRepository.findAll())
                .thenReturn(List.of(first, second, third));

        // Act
        List<Appointment> result =
                service.getPatientAppointments(10);

        // Assert
        assertEquals(2, result.size());
        assertEquals(10, result.get(0).getPatientId());
        assertEquals(10, result.get(1).getPatientId());

        verify(appointmentRepository).findAll();
        verifyNoInteractions(doctorRepository);
    }
}