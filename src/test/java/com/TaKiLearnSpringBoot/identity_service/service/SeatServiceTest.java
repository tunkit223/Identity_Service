package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.SeatSelectionRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.SeatSelectionResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Seat;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.SeatRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource("/test.properties")
class SeatServiceTest {

    @Autowired
    private SeatService seatService;

    @MockitoBean
    private SeatRepository seatRepository;

    private List<Seat> st001Seats;
    private List<Seat> st002Seats;

    @BeforeEach
    void init() {
        st001Seats = List.of(
                Seat.builder().seatId("A1").showtimeId("ST001").booked(false).price(100000).build(),
                Seat.builder().seatId("C5").showtimeId("ST001").booked(false).price(80000).build(),
                Seat.builder().seatId("A1").showtimeId("ST001").booked(true).price(100000).build()
        );

        st002Seats = List.of(
                Seat.builder().seatId("A1").showtimeId("ST002").booked(false).price(80000).build()
        );

        when(seatRepository.canConnect()).thenReturn(true);
    }

    // TC01: ST001, A1, 9 seats (VIP) → 900000, success
    @Test
    void select_validSeat_success() {
        when(seatRepository.findByShowtimeId("ST001")).thenReturn(st001Seats);

        SeatSelectionRequest req = new SeatSelectionRequest("ST001", "A1", 9, 100000);
        SeatSelectionResponse res = seatService.selectSeat(req);

        Assertions.assertThat(res.getTotalPrice()).isEqualTo(900000);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    //  TC02: ST002, C5, 10 seats (Standard) → 800000, success
    @Test
    void select_standardSeat_success() {
        when(seatRepository.findByShowtimeId("ST002")).thenReturn(st002Seats);

        SeatSelectionRequest req = new SeatSelectionRequest("ST002", "A1", 10, 80000);
        SeatSelectionResponse res = seatService.selectSeat(req);

        Assertions.assertThat(res.getTotalPrice()).isEqualTo(800000);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    // ️ TC03: ST999 → SHOWTIME_NOT_FOUND
    @Test
    void select_invalidShowtime_throwsException() {
        when(seatRepository.findByShowtimeId("ST999")).thenReturn(List.of());

        SeatSelectionRequest req = new SeatSelectionRequest("ST999", "A1", 1, 100000);

        AppException ex = assertThrows(AppException.class, () -> seatService.selectSeat(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.SHOWTIME_NOT_FOUND);
    }

    // ️ TC04: Invalid SeatID → INVALID_SEAT_ID
    @Test
    void select_invalidSeatId_throwsException() {
        when(seatRepository.findByShowtimeId("ST001")).thenReturn(st001Seats);

        SeatSelectionRequest req = new SeatSelectionRequest("ST001", "Z99", 1, 100000);

        AppException ex = assertThrows(AppException.class, () -> seatService.selectSeat(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_SEAT_ID);
    }

    // ️ TC05: Seat already booked → SEAT_ALREADY_BOOKED
    @Test
    void select_bookedSeat_throwsException() {
        Seat bookedSeat = Seat.builder().seatId("A1").showtimeId("ST001").booked(true).price(100000).build();
        when(seatRepository.findByShowtimeId("ST001")).thenReturn(List.of(bookedSeat));

        SeatSelectionRequest req = new SeatSelectionRequest("ST001", "A1", 1, 100000);

        AppException ex = assertThrows(AppException.class, () -> seatService.selectSeat(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.SEAT_ALREADY_BOOKED);
    }

    // ️ TC06: Too many seats selected (>10) → TOO_MANY_SEATS_SELECTED
    @Test
    void select_tooManySeats_throwsException() {
        when(seatRepository.findByShowtimeId("ST001")).thenReturn(st001Seats);

        SeatSelectionRequest req = new SeatSelectionRequest("ST001", "A1", 11, 100000);

        AppException ex = assertThrows(AppException.class, () -> seatService.selectSeat(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.TOO_MANY_SEATS_SELECTED);
    }

    // ️ TC07: 0 seats → total=0, "Please select seat"
    @Test
    void select_zeroSeats_returnPleaseSelect() {
        when(seatRepository.findByShowtimeId("ST001")).thenReturn(st001Seats);

        SeatSelectionRequest req = new SeatSelectionRequest("ST001", "A1", 0, 100000);
        SeatSelectionResponse res = seatService.selectSeat(req);

        Assertions.assertThat(res.getTotalPrice()).isEqualTo(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("Please select seat");
    }

    // ️ TC08: null showtime → SHOWTIME_NOT_FOUND
    @Test
    void select_nullShowtime_throwErrorCode() {
        SeatSelectionRequest req = new SeatSelectionRequest(null, "A1", 1, 100000);

        AppException ex = assertThrows(AppException.class, () -> seatService.selectSeat(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.SHOWTIME_NOT_FOUND);
    }
}
