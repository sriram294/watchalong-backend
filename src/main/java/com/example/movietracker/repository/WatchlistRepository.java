package com.example.movietracker.repository;

import com.example.movietracker.model.Movie;
import com.example.movietracker.model.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    Watchlist findByUserEmail(String userEmail);

    void deleteByMovieIdsContaining(String movieId);
}
