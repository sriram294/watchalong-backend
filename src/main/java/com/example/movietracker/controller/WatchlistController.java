package com.example.movietracker.controller;

import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.model.Movie;
import com.example.movietracker.model.Watchlist;
import com.example.movietracker.repository.WatchlistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    private static final Logger logger = LoggerFactory.getLogger(WatchlistController.class);

    private final WatchlistRepository watchlistRepository;

    public WatchlistController(WatchlistRepository watchlistRepository) {
        this.watchlistRepository = watchlistRepository;
    }

    // GET: /api/watchlist?userEmail=xyz
    @GetMapping
    public Watchlist getWatchlist(@AuthenticationPrincipal OidcUser oidcUser) {
        return watchlistRepository.findByUserEmail(oidcUser.getEmail());
    }

    // POST: /api/watchlist/add
    @PostMapping("/add-movie")
    public ResponseEntity<Watchlist> addMovie(@RequestParam String movieId, @AuthenticationPrincipal OidcUser oidcUser) {
        Watchlist wList = watchlistRepository.findByUserEmail(oidcUser.getEmail());
        if (wList==null) {;
            wList = new Watchlist();
            wList.setUserEmail(oidcUser.getEmail());
        }
        System.out.println("Adding movie to watchlist: " + movieId);
        logger.info("Adding movie to watchlist: {}", movieId);
        wList.addMovie(movieId);
        watchlistRepository.save(wList);
        return ResponseEntity.ok(wList);
    }

    // DELETE: /api/watchlist/remove?movieId=123
    @Transactional
    @DeleteMapping("/remove")
    public ResponseEntity<Watchlist> removeFromWatchlist(@RequestParam String movieId, @AuthenticationPrincipal OidcUser oidcUser) {
        System.out.println("Removing movie from watchlist: " + movieId);

        Watchlist wList = watchlistRepository.findByUserEmail(oidcUser.getEmail());
        if (wList != null) {
            logger.info("Removing movie from watchlist: {}", movieId);
            wList.removeMovie(movieId); // Assumes Watchlist has a removeMovie(String) method
            watchlistRepository.save(wList);
        }
        return ResponseEntity.ok(wList);
    }
}
