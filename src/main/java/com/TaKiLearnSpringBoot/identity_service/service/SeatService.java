package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.SeatSelectionRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.SeatSelectionResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Seat;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatSelectionResponse selectSeat(SeatSelectionRequest req) {

        if (!seatRepository.canConnect()) {
            throw new AppException(ErrorCode.SHOWTIME_NOT_FOUND);
        }

        if (req.getShowtimeId() == null) {
            throw new AppException(ErrorCode.SHOWTIME_NOT_FOUND);
        }

        List<Seat> seats = seatRepository.findByShowtimeId(req.getShowtimeId());
        if (seats == null || seats.isEmpty()) {
            throw new AppException(ErrorCode.SHOWTIME_NOT_FOUND);
        }

        // tìm ghế
        Optional<Seat> seatOpt = seats.stream()
                .filter(s -> s.getSeatId().equalsIgnoreCase(req.getSeatId()))
                .findFirst();

        if (seatOpt.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_SEAT_ID);
        }

        Seat seat = seatOpt.get();

        // đã đặt
        if (seat.isBooked()) {
            throw new AppException(ErrorCode.SEAT_ALREADY_BOOKED);
        }

        // quá số lượng
        if (req.getNumberOfSeats() > 10) {
            throw new AppException(ErrorCode.TOO_MANY_SEATS_SELECTED);
        }

        if (req.getNumberOfSeats() <= 0) {
            return SeatSelectionResponse.builder()
                    .totalPrice(0)
                    .message("Please select seat")
                    .build();
        }


        double total = seat.getPrice() * req.getNumberOfSeats();

        return SeatSelectionResponse.builder()
                .totalPrice(total)
                .message("success")
                .build();
    }
}

