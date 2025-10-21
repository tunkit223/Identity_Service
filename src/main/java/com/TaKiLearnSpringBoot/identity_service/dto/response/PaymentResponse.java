package com.TaKiLearnSpringBoot.identity_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponse {
    private String paymentId;
    private double paidAmount;
    private String message;
}
