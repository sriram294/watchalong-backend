package com.example.movietracker.controller;

import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.model.Movie;
import com.example.movietracker.model.Watchlist;
import com.example.movietracker.repository.WatchlistRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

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
    public ResponseEntity<Watchlist> addMovie(@RequestBody String movieId, @AuthenticationPrincipal OidcUser oidcUser) {
        Watchlist wList = watchlistRepository.findByUserEmail(oidcUser.getEmail());
        if (wList==null) {;
            wList = new Watchlist();
            wList.setUserEmail(oidcUser.getEmail());
        }

        wList.addMovie(movieId);
        watchlistRepository.save(wList);
        return ResponseEntity.ok(wList);
    }

    // DELETE: /api/watchlist/remove?userEmail=xyz&movieId=123
    @DeleteMapping("/remove")
    public void removeFromWatchlist(@RequestParam String userEmail,
                                    @RequestParam String movieId) {
         watchlistRepository.deleteByMovieIdsContaining(movieId);
    }
}
