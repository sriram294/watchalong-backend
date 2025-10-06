package com.example.movietracker.controller;

import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.model.Movie;
import com.example.movietracker.model.User;
import com.example.movietracker.model.Watchlist;
import com.example.movietracker.repository.MovieRepository;
import com.example.movietracker.repository.UserRepository;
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
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public WatchlistController(WatchlistRepository watchlistRepository, MovieRepository movieRepository, UserRepository userRepository) {
        this.watchlistRepository = watchlistRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    // GET: /api/watchlist?userEmail=xyz
    @GetMapping
   public List<Movie> getWatchlist(@AuthenticationPrincipal OidcUser oidcUser) {
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElse(null);
        if (user == null) return null;
        Watchlist wList = watchlistRepository.findByUser(user);
        if (wList == null) {
            wList = watchlistRepository.save(new Watchlist(user));
        }
        return wList.getMovies();
    }

    // POST: /api/watchlist/add
    @PostMapping("/add-movie")
    public ResponseEntity<List<Movie>> addMovie(@RequestParam String movieId, @RequestParam String title, @AuthenticationPrincipal OidcUser oidcUser) {
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElse(null);
        if (user == null) return ResponseEntity.badRequest().build();
        Watchlist wList = watchlistRepository.findByUser(user);
        if (wList == null) {
            wList = new Watchlist();
            wList.setUser(user);
        }
        Movie movie = movieRepository.findById(movieId).orElseGet(() -> movieRepository.save(new Movie(movieId, title)));
        if (!wList.getMovies().contains(movie)) {
            wList.addMovie(movie);
            watchlistRepository.save(wList);
        }
        return ResponseEntity.ok(wList.getMovies());
    }

    // DELETE: /api/watchlist/remove?movieId=123
    @Transactional
    @DeleteMapping("/remove")
    public ResponseEntity<List<Movie>> removeFromWatchlist(@RequestParam String movieId, @AuthenticationPrincipal OidcUser oidcUser) {
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElse(null);
        if (user == null) return ResponseEntity.badRequest().build();
        Watchlist wList = watchlistRepository.findByUser(user);
        if (wList != null) {
            Movie movie = movieRepository.findById(movieId).orElse(null);
            if (movie != null) {
                wList.removeMovie(movie);
                watchlistRepository.save(wList);
            }
        }
        return ResponseEntity.ok(wList.getMovies());
    }
}
