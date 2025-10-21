package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.MovieFilterRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.MovieFilterResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Movie;
import com.TaKiLearnSpringBoot.identity_service.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieFilterResponse filterMovies(MovieFilterRequest req) {

        // 🔹 Kiểm tra kết nối DB hoặc dữ liệu null
        if (!movieRepository.canConnect()) {
            return MovieFilterResponse.builder()
                    .movies(null)
                    .message("No screening available.")
                    .build();
        }

        List<Movie> dbMovies = movieRepository.findAll();
        if (dbMovies == null || dbMovies.isEmpty()) {
            return MovieFilterResponse.builder()
                    .movies(Collections.emptyList())
                    .message("No screening available.")
                    .build();
        }

        // 🔹 Không hiển thị phim Past — chỉ lọc Today
        if ("Past".equalsIgnoreCase(req.getDate())) {
            return MovieFilterResponse.builder()
                    .movies(Collections.emptyList())
                    .message("No screening available.")
                    .build();
        }

        // 🔹 Lọc theo movie name và screening date
        List<Movie> result = dbMovies.stream()
                .filter(m -> "Today".equalsIgnoreCase(m.getScreeningDate())) // chỉ chọn Today
                .filter(m -> req.getMovieName() == null ||
                        m.getTitle().equalsIgnoreCase(req.getMovieName()))
                .collect(Collectors.toList());

        // 🔹 Xử lý kết quả
        if (result.isEmpty()) {
            return MovieFilterResponse.builder()
                    .movies(Collections.emptyList())
                    .message("No screening available.")
                    .build();
        }

        return MovieFilterResponse.builder()
                .movies(result)
                .message("success")
                .build();
    }
}