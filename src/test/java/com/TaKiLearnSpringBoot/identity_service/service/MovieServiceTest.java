package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.MovieFilterRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.MovieFilterResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Movie;
import com.TaKiLearnSpringBoot.identity_service.repository.MovieRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource("/test.properties")
class MovieServiceTest {

    @Autowired
    private MovieService movieService;

    @MockitoBean
    private MovieRepository movieRepository;

    private List<Movie> hasData;
    private List<Movie> emptyData;

    @BeforeEach
    void init() {
        hasData = List.of(
                new Movie("Mưa đỏ", "Today"),
                new Movie("Avatar", "Past"),
                new Movie("Spider-Man", "Today")
        );

        emptyData = List.of();
        when(movieRepository.canConnect()).thenReturn(true);
    }

    // UTCID01: null movie + Today + HasData → list(size>0), "success"
    @Test
    void filter_nullMovie_today_hasData_success() {
        when(movieRepository.findAll()).thenReturn(hasData);

        MovieFilterRequest req = new MovieFilterRequest(null, "Today");
        MovieFilterResponse res = movieService.filterMovies(req);

        Assertions.assertThat(res.getMovies().size()).isGreaterThan(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    // UTCID02: "Mưa đỏ" + Today + HasData → list(size>0), "success"
    @Test
    void filter_muaDo_today_success() {
        when(movieRepository.findAll()).thenReturn(hasData);

        MovieFilterRequest req = new MovieFilterRequest("Mưa đỏ", "Today");
        MovieFilterResponse res = movieService.filterMovies(req);

        Assertions.assertThat(res.getMovies().size()).isGreaterThan(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    // UTCID03: "NonExistentMovie" + Today + HasData → list(size=0), "No screening available."
    @Test
    void filter_nonExistentMovie_today_noScreening() {
        when(movieRepository.findAll()).thenReturn(hasData);

        MovieFilterRequest req = new MovieFilterRequest("NonExistentMovie", "Today");
        MovieFilterResponse res = movieService.filterMovies(req);

        Assertions.assertThat(res.getMovies().size()).isEqualTo(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("No screening available.");
    }

    // UTCID04: null movie + Past + Empty → list(size=0), "No screening available."
    @Test
    void filter_nullMovie_past_emptyDb_noScreening() {
        when(movieRepository.findAll()).thenReturn(emptyData);

        MovieFilterRequest req = new MovieFilterRequest(null, "Past");
        MovieFilterResponse res = movieService.filterMovies(req);

        Assertions.assertThat(res.getMovies().size()).isEqualTo(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("No screening available.");
    }

    // UTCID05: null movie + Past + HasData → list(size=0), "No screening available."
    @Test
    void filter_nullMovie_past_hasData_noScreening() {
        when(movieRepository.findAll()).thenReturn(hasData);

        MovieFilterRequest req = new MovieFilterRequest(null, "Past");
        MovieFilterResponse res = movieService.filterMovies(req);

        Assertions.assertThat(res.getMovies().size()).isEqualTo(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("No screening available.");
    }
}
