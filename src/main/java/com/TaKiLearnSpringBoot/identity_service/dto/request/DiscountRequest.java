package com.TaKiLearnSpringBoot.identity_service.dto.request;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscountRequest {
    private String customerType;
    private double seatPrice;
}
