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
    public List<Watchlist> getWatchlist(@RequestParam String userEmail) {
        return watchlistRepository.findByUserEmail(userEmail);
    }

    // POST: /api/watchlist/add
    @PostMapping("/add-movie")
    public ResponseEntity<Watchlist> addMovie(@RequestParam Movie movie,@AuthenticationPrincipal OidcUser oidcUser) {
        List<Watchlist> wList = watchlistRepository.findByUserEmail(oidcUser.getEmail());
        if (wList.isEmpty()) return ResponseEntity.notFound().build();
        Watchlist w = wList.get(0);
        // simple add; in real app check duplicates
        w.setMovieIds(movie.getId());
        watchlistRepository.save(w);
        return ResponseEntity.ok(w);
    }

    // DELETE: /api/watchlist/remove?userEmail=xyz&movieId=123
    @DeleteMapping("/remove")
    public void removeFromWatchlist(@RequestParam String userEmail,
                                    @RequestParam String movieId) {
        watchlistRepository.deleteByUserEmailAndMovieId(userEmail, movieId);
    }
}
