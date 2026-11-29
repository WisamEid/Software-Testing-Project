
package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @ParameterizedTest
    @MethodSource("invalidBookingRequests")
    void shouldRejectInvalidBookingRequestsWithoutUsingDependencies(
            BookingRequest invalidRequest
    ) {
        // Act
        BookingResult result = bookingManager.book(invalidRequest);

        // Assert
        assertFalse(result.successful());

        verifyNoInteractions(
                paymentGateway,
                notificationService,
                eventRepository
        );
    }

    static Stream<BookingRequest> invalidBookingRequests() {
        return Stream.of(
                new BookingRequest(null, "EVENT-001", 2, 5000),
                new BookingRequest("", "EVENT-001", 2, 5000),
                new BookingRequest("   ", "EVENT-001", 2, 5000),

                new BookingRequest("CUST-001", null, 2, 5000),
                new BookingRequest("CUST-001", "", 2, 5000),
                new BookingRequest("CUST-001", "   ", 2, 5000),

                new BookingRequest("CUST-001", "EVENT-001", 0, 5000),
                new BookingRequest("CUST-001", "EVENT-001", 6, 5000),

                new BookingRequest("CUST-001", "EVENT-001", 2, 0),
                new BookingRequest("CUST-001", "EVENT-001", 2, -100)
        );
    }

    @Test
    void shouldRejectBookingWhenEventIsSoldOut() {
        // Arrange
        BookingRequest request = new BookingRequest(
                "CUST-002",
                "EVENT-002",
                2,
                5000
        );

        when(eventRepository.isSoldOut("EVENT-002"))
                .thenReturn(true);

        // Act
        BookingResult result = bookingManager.book(request);

        // Assert
        assertFalse(result.successful());
        assertEquals(null, result.transactionId());

        verify(eventRepository, times(1))
                .isSoldOut("EVENT-002");

        verifyNoInteractions(
                paymentGateway,
                notificationService
        );

        verifyNoMoreInteractions(eventRepository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectBookingWhenPaymentFails(String transactionId) {
        // Arrange
        BookingRequest request = new BookingRequest(
                "CUST-003",
                "EVENT-003",
                2,
                5000
        );

        long expectedTotal = 10000;

        when(eventRepository.isSoldOut("EVENT-003"))
                .thenReturn(false);

        when(paymentGateway.processPayment(expectedTotal))
                .thenReturn(transactionId);

        // Act
        BookingResult result = bookingManager.book(request);

        // Assert
        assertFalse(result.successful());
        assertEquals(null, result.transactionId());

        verify(eventRepository, times(1))
                .isSoldOut("EVENT-003");

        verify(paymentGateway, times(1))
                .processPayment(expectedTotal);

        verifyNoInteractions(notificationService);

        verifyNoMoreInteractions(
                paymentGateway,
                eventRepository
        );
    }
}
