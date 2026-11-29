
package edu.course.booking;

public class BookingManager {

    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;

    public BookingManager(
            IPaymentGateway paymentGateway,
            INotificationService notificationService,
            IEventRepository eventRepository) {

        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.eventRepository = eventRepository;
    }

    public BookingResult book(BookingRequest request) {

        // Reject invalid requests before using any dependency.
        if (!isValidRequest(request)) {
            return new BookingResult(false, null);
        }

        // Check event availability.
        boolean soldOut = eventRepository.isSoldOut(request.eventId());

        if (soldOut) {
            return new BookingResult(false, null);
        }

        // Calculate the total booking amount.
        long totalAmountInCents =
                request.ticketQuantity() * request.pricePerTicketInCents();

        // Process payment.
        String transactionId =
                paymentGateway.processPayment(totalAmountInCents);

        // Reject the booking if payment did not return a valid transaction ID.
        if (transactionId == null || transactionId.isBlank()) {
            return new BookingResult(false, null);
        }

        // Save the booking only after successful payment.
        eventRepository.saveBooking(request);

        // Send confirmation only after successful payment.
        notificationService.sendConfirmation(request, transactionId);

        return new BookingResult(true, transactionId);
    }

    private boolean isValidRequest(BookingRequest request) {

        if (request == null) {
            return false;
        }

        if (request.customerId() == null || request.customerId().isBlank()) {
            return false;
        }

        if (request.eventId() == null || request.eventId().isBlank()) {
            return false;
        }

        if (request.ticketQuantity() < 1 || request.ticketQuantity() > 5) {
            return false;
        }

        return request.pricePerTicketInCents() > 0;
    }
}
