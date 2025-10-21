package com.TaKiLearnSpringBoot.identity_service.dto.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    private String bookingId;
    private String paymentMethod;
    private double paymentAmount;
}