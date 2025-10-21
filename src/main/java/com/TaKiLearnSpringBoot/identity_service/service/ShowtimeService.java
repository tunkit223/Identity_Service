package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.ShowtimeRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.ShowtimeResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Showtime;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;

    public ShowtimeResponse selectShowtime(ShowtimeRequest req) {

        // Không kết nối được
        if (!showtimeRepository.canConnect()) {
            throw new AppException(ErrorCode.INVALID_SHOWTIME_ID);
        }

        // ID null
        if (req.getShowtimeId() == null) {
            throw new AppException(ErrorCode.INVALID_SHOWTIME_ID);
        }

        var optShow = showtimeRepository.findById(req.getShowtimeId());
        if (optShow.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_SHOWTIME_ID);
        }

        Showtime show = optShow.get();

        // Movie ID không khớp
        if (!show.getMovieId().equals(req.getMovieId())) {
            throw new AppException(ErrorCode.INVALID_SHOWTIME_ID);
        }

        // Hết ghế
        if (show.getSeatAvailable() <= 0) {
            throw new AppException(ErrorCode.SHOWTIME_FULL);
        }

        // Thành công
        return ShowtimeResponse.builder()
                .showtime(show)
                .message("success")
                .build();
    }
}