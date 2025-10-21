package com.TaKiLearnSpringBoot.identity_service.dto.request;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieFilterRequest {
    private String movieName;
    private String date;
}
