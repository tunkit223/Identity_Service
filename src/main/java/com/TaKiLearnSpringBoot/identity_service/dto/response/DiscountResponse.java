package com.TaKiLearnSpringBoot.identity_service.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscountResponse {
    private double finalPrice;
    private String message;
}
