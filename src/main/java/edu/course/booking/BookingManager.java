
package edu.course.booking;

public class BookingManager {

    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;

    public BookingManager(
            IPaymentGateway paymentGateway,
            INotificationService notificationService,
            IEventRepository eventRepository
    ) {
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.eventRepository = eventRepository;
    }

    public BookingResult book(BookingRequest request) {
        boolean soldOut = eventRepository.isSoldOut(request.eventId());

        if (soldOut) {
            return new BookingResult(false, null);
        }

        long totalAmountInCents =
                request.ticketQuantity() * request.pricePerTicketInCents();

        String transactionId =
                paymentGateway.processPayment(totalAmountInCents);

        eventRepository.saveBooking(request);

        notificationService.sendConfirmation(request, transactionId);

        return new BookingResult(true, transactionId);
    }
}
