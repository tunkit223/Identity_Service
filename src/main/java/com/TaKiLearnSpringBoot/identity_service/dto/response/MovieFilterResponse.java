package com.TaKiLearnSpringBoot.identity_service.dto.response;

import com.TaKiLearnSpringBoot.identity_service.entity.Movie;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieFilterResponse {
    private List<Movie> movies;
    private String message;
}