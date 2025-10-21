package com.TaKiLearnSpringBoot.identity_service.repository;

import com.TaKiLearnSpringBoot.identity_service.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie,String> {
    default boolean canConnect() {
        return true;
    }
}
