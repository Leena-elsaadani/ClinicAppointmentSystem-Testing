
package clinic.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleApplicationTest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        originalIn = System.in;
        originalOut = System.out;
        output = new ByteArrayOutputStream();

        System.setOut(new PrintStream(
                output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private String runApplication(String input) {
        System.setIn(new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)));

        new ConsoleApplication().start();

        return output.toString(StandardCharsets.UTF_8);
    }

    private String futureDate(int minutes) {
        return LocalDateTime.now()
                .plusMinutes(minutes)
                .withSecond(0)
                .withNano(0)
                .toString();
    }

    @Test
    void shouldDisplayMenuAndExit() {
        String result = runApplication("0\n");

        assertTrue(result.contains("CLINIC APPOINTMENT SYSTEM"));
        assertTrue(result.contains("1. Show Doctors"));
        assertTrue(result.contains("8. Complete Appointment"));
        assertTrue(result.contains("Goodbye!"));
    }

    @Test
    void shouldHandleInvalidMenuChoice() {
        String result = runApplication("invalid\n0\n");

        assertTrue(result.contains("Invalid menu choice."));
        assertTrue(result.contains("Goodbye!"));
    }

    @Test
    void shouldShowDoctors() {
        String result = runApplication("1\n0\n");

        assertTrue(result.contains("Dr. Sara"));
        assertTrue(result.contains("Dr. Omar"));
        assertTrue(result.contains("Dr. Mariam"));
        assertTrue(result.contains("Dr. Ali"));
    }

    @Test
    void shouldBookAppointmentSuccessfully() {
        String date = futureDate(180);

        String result = runApplication(
                "2\n1\n1\n" + date + "\n0\n");

        assertTrue(result.contains("Booking successful!"));
        assertTrue(result.contains("Appointment ID: 1"));
    }

    @Test
    void shouldHandleInvalidBookingPatientId() {
        String result = runApplication(
                "2\nabc\n0\n");

        assertTrue(result.contains("Error:"));
    }

    @Test
    void shouldRejectBookingWithUnavailableDoctor() {
        String date = futureDate(180);

        String result = runApplication(
                "2\n1\n4\n" + date + "\n0\n");

        assertTrue(result.contains("Doctor is currently unavailable"));
    }

    @Test
    void shouldShowNoAppointmentsForPatient() {
        String result = runApplication("3\n1\n0\n");

        assertTrue(result.contains("No appointments found."));
    }

    @Test
    void shouldHandleInvalidPatientIdWhenViewingAppointments() {
        String result = runApplication("3\nabc\n0\n");

        assertTrue(result.contains("Error:"));
    }

    @Test
    void shouldViewPatientAppointmentsAfterBooking() {
        String date = futureDate(180);

        String result = runApplication(
                "2\n1\n1\n" + date + "\n" +
                        "3\n1\n0\n");

        assertTrue(result.contains("Booking successful!"));
        assertTrue(result.contains("Appointment ID: 1"));
    }

    @Test
    void shouldConfirmAppointmentSuccessfully() {
        String date = futureDate(180);

        String result = runApplication(
                "2\n1\n1\n" + date + "\n" +
                        "4\n1\n0\n");

        assertTrue(result.contains("Appointment confirmed."));
    }

    @Test
    void shouldCancelAppointmentSuccessfully() {
        String date = futureDate(180);

        String result = runApplication(
                "2\n1\n1\n" + date + "\n" +
                        "5\n1\n0\n");

        assertTrue(result.contains("Appointment cancelled."));
    }

    @Test
    void shouldRescheduleAppointmentSuccessfully() {
        String originalDate = futureDate(180);
        String newDate = futureDate(300);

        String result = runApplication(
                "2\n1\n1\n" + originalDate + "\n" +
                        "6\n1\n" + newDate + "\n0\n");

        assertTrue(result.contains("Appointment rescheduled."));
    }

    @Test
    void shouldHandleInvalidAppointmentId() {
        String result = runApplication("4\n-1\n0\n");

        assertTrue(result.contains("Error:"));
    }

    @Test
    void shouldHandleInvalidReschedulingDate() {
        String result = runApplication(
                "6\n1\ninvalid-date\n0\n");

        assertTrue(result.contains("Error:"));
    }

    @Test
    void shouldCheckInAppointmentSuccessfully() {
        String date = futureDate(10);

        String result = runApplication(
                "2\n1\n1\n" + date + "\n" +
                        "4\n1\n" +
                        "7\n1\n0\n");

        assertTrue(result.contains("Booking successful!"));
        assertTrue(result.contains("Appointment confirmed."));
        assertTrue(result.contains("Check-in successful."));
    }

    @Test
    void shouldRejectCompletingAppointmentBeforeScheduledTime() {
        String date = futureDate(10);

        String result = runApplication(
                "2\n1\n1\n" + date + "\n" +
                        "4\n1\n" +
                        "7\n1\n" +
                        "8\n1\n0\n");

        assertTrue(result.contains("Check-in successful."));
        assertTrue(result.contains(
                "Appointment cannot be completed before its scheduled time"));
    }
}
