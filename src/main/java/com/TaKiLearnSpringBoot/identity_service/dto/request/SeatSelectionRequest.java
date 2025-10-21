package com.TaKiLearnSpringBoot.identity_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatSelectionRequest {
    private String showtimeId;
    private String seatId;
    private int numberOfSeats;
    private double seatPrice;
}
