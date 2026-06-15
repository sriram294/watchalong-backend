package com.example.movietracker.controller;

import com.example.movietracker.model.Movie;
import com.example.movietracker.service.WatchlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    public ResponseEntity<List<Movie>> getWatchlist(@AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(watchlistService.getWatchlist(oidcUser.getEmail()));
    }

    @PostMapping("/add-movie")
    public ResponseEntity<List<Movie>> addMovie(@RequestParam String movieId,
                                                @RequestParam String title,
                                                @RequestParam(required = false) String posterPath,
                                                @RequestParam(required = false) Integer releaseYear,
                                                @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(watchlistService.addMovie(oidcUser.getEmail(), movieId, title, posterPath, releaseYear));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<List<Movie>> removeFromWatchlist(@RequestParam String movieId,
                                                           @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(watchlistService.removeMovie(oidcUser.getEmail(), movieId));
    }
}
