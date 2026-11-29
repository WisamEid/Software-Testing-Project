
package edu.course.booking;

public record BookingResult(
        boolean successful,
        String transactionId
) {
}
