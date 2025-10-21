package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.ShowtimeRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.ShowtimeResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Showtime;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.ShowtimeRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource("/test.properties")
class ShowtimeServiceTest {

    @Autowired
    private ShowtimeService showtimeService;

    @MockitoBean
    private ShowtimeRepository showtimeRepository;

    private Showtime validShow;

    @BeforeEach
    void init() {
        validShow = Showtime.builder()
                .id("ST01")
                .movieId("MV01")
                .seatAvailable(5)
                .time("2025-10-22T19:00")
                .build();

        when(showtimeRepository.canConnect()).thenReturn(true);
    }

    // TC01: Valid showtime -> success
    @Test
    void select_validShowtime_success() {
        when(showtimeRepository.findById("ST01")).thenReturn(Optional.of(validShow));

        ShowtimeRequest req = new ShowtimeRequest("ST01", "MV01", "Guest");
        ShowtimeResponse res = showtimeService.selectShowtime(req);

        Assertions.assertThat(res.getShowtime()).isNotNull();
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    //  TC02: invalid showtime ID -> INVALID_SHOWTIME_ID
    @Test
    void select_invalidShowtime_throwsErrorCode() {
        when(showtimeRepository.findById("ST99")).thenReturn(Optional.empty());

        ShowtimeRequest req = new ShowtimeRequest("ST99", "MV01", "Member");

        AppException ex = assertThrows(AppException.class, () -> showtimeService.selectShowtime(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_SHOWTIME_ID);
    }

    //  TC03: movie ID mismatch -> INVALID_SHOWTIME_ID
    @Test
    void select_mismatchMovie_throwsErrorCode() {
        when(showtimeRepository.findById("ST01")).thenReturn(Optional.of(validShow));

        ShowtimeRequest req = new ShowtimeRequest("ST01", "MV02", "Guest");

        AppException ex = assertThrows(AppException.class, () -> showtimeService.selectShowtime(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_SHOWTIME_ID);
    }

    //  TC04: seat = 0 -> SHOWTIME_FULL
    @Test
    void select_showtimeFull_throwErrorCode() {
        Showtime fullShow = Showtime.builder()
                .id("ST01").movieId("MV01").seatAvailable(0).build();

        when(showtimeRepository.findById("ST01")).thenReturn(Optional.of(fullShow));

        ShowtimeRequest req = new ShowtimeRequest("ST01", "MV01", "Guest");

        AppException ex = assertThrows(AppException.class, () -> showtimeService.selectShowtime(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.SHOWTIME_FULL);
    }

    //  TC05: null ID -> INVALID_SHOWTIME_ID
    @Test
    void select_nullShowtimeId_throwErrorCode() {
        ShowtimeRequest req = new ShowtimeRequest(null, "MV01", "Guest");

        AppException ex = assertThrows(AppException.class, () -> showtimeService.selectShowtime(req));
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_SHOWTIME_ID);
    }
}
