package com.example.movietracker.repository;

import com.example.movietracker.model.User;
import com.example.movietracker.model.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    Watchlist findByUser(User user);
}
