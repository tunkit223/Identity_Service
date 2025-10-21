package com.TaKiLearnSpringBoot.identity_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShowtimeRequest {
    private String showtimeId;
    private String movieId;
    private String userType;
}
