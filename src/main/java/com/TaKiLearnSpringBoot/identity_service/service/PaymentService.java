package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.PaymentRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.PaymentResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Booking;
import com.TaKiLearnSpringBoot.identity_service.entity.Payment;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.BookingRepository;
import com.TaKiLearnSpringBoot.identity_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentResponse processPayment(PaymentRequest req) {

        // Kiểm tra booking tồn tại
        Booking booking = bookingRepository.findById(req.getBookingId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        //  Kiểm tra phương thức thanh toán
        if (req.getPaymentMethod() == null || req.getPaymentMethod().isBlank()) {
            throw new AppException(ErrorCode.INVALID_TYPING);
        }

        // Kiểm tra số tiền
        if (req.getPaymentAmount() < booking.getTotalPrice()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        //  Thanh toán thành công
        Payment payment = Payment.builder()
                .id(UUID.randomUUID().toString())
                .booking(booking)
                .paymentMethod(req.getPaymentMethod())
                .paymentAmount(req.getPaymentAmount())
                .status("success")
                .build();

        paymentRepository.save(payment);

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .paidAmount(req.getPaymentAmount())
                .message("Payment success")
                .build();
    }
}
