
package edu.course.booking;

/**
 * Defines the payment gateway operations used by the booking system.
 */
public interface IPaymentGateway {

    /**
     * Processes a payment for the specified amount.
     *
     * @param amountInCents the payment amount in cents; must be positive
     * @return a nonblank transaction ID when payment succeeds;
     *         null, an empty string, or a blank string when payment fails
     */
    String processPayment(long amountInCents);
}
