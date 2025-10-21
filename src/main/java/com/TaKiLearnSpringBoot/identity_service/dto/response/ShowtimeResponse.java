package com.TaKiLearnSpringBoot.identity_service.dto.response;

import com.TaKiLearnSpringBoot.identity_service.entity.Showtime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowtimeResponse {
    private Showtime showtime;
    private String message;
}