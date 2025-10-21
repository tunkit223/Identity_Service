package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.PaymentRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.PaymentResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Booking;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.repository.BookingRepository;
import com.TaKiLearnSpringBoot.identity_service.repository.PaymentRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.mockito.Mockito.when;

class PaymentServiceTest {

    @Mock
    BookingRepository bookingRepository;

    @Mock
    PaymentRepository paymentRepository;

    @InjectMocks
    PaymentService paymentService;

    public PaymentServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testPayment_Success_Cash() {
        Booking booking = Booking.builder().id("B001").totalPrice(90000).build();
        when(bookingRepository.findById("B001")).thenReturn(Optional.of(booking));

        PaymentRequest req = new PaymentRequest("B001", "Cash", 90000);
        PaymentResponse res = paymentService.processPayment(req);

        Assertions.assertThat(res.getMessage()).isEqualTo("Payment success");
        Assertions.assertThat(res.getPaidAmount()).isEqualTo(90000);
    }

    @Test
    void testPayment_MethodNotSelected() {
        Booking booking = Booking.builder().id("B002").totalPrice(90000).build();
        when(bookingRepository.findById("B002")).thenReturn(Optional.of(booking));

        PaymentRequest req = new PaymentRequest("B002", "", 90000);

        Assertions.assertThatThrownBy(() -> paymentService.processPayment(req))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("Payment method not selected");
    }

    @Test
    void testPayment_NotEnoughAmount() {
        Booking booking = Booking.builder().id("B003").totalPrice(90000).build();
        when(bookingRepository.findById("B003")).thenReturn(Optional.of(booking));

        PaymentRequest req = new PaymentRequest("B003", "E-Wallet", 5000);

        Assertions.assertThatThrownBy(() -> paymentService.processPayment(req))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("Payment amount is not enough");
    }

    @Test
    void testPayment_BookingNotFound() {
        when(bookingRepository.findById("B999")).thenReturn(Optional.empty());

        PaymentRequest req = new PaymentRequest("B999", "Cash", 90000);

        Assertions.assertThatThrownBy(() -> paymentService.processPayment(req))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("Booking not found");
    }
}
