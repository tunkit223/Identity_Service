package com.TaKiLearnSpringBoot.identity_service.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    private int resultCode; // 1: success, 2: invalid
    private String message; // log message
}