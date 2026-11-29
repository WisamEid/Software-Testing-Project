
package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingManagerTest {

    @Mock
    private IPaymentGateway paymentGateway;

    @Mock
    private INotificationService notificationService;

    @Mock
    private IEventRepository eventRepository;

    private BookingManager bookingManager;

    @BeforeEach
    void setUp() {
        bookingManager = new BookingManager(
                paymentGateway,
                notificationService,
                eventRepository
        );
    }

    @Test
    void shouldCompleteBookingSuccessfully() {
        // Arrange
        BookingRequest request = new BookingRequest(
                "CUST-001",
                "EVENT-001",
                2,
                5000
        );

        long expectedTotal = 10000;
        String expectedTransactionId = "TXN-12345";

        when(eventRepository.isSoldOut("EVENT-001"))
                .thenReturn(false);

        when(paymentGateway.processPayment(expectedTotal))
                .thenReturn(expectedTransactionId);

        // Act
        BookingResult result = bookingManager.book(request);

        // Assert
        assertTrue(result.successful());
        assertEquals(expectedTransactionId, result.transactionId());

        verify(eventRepository, times(1))
                .isSoldOut("EVENT-001");

        verify(paymentGateway, times(1))
                .processPayment(expectedTotal);

        verify(eventRepository, times(1))
                .saveBooking(request);

        verify(notificationService, times(1))
                .sendConfirmation(request, expectedTransactionId);

        verifyNoMoreInteractions(
                paymentGateway,
                notificationService,
                eventRepository
        );
    }
}
