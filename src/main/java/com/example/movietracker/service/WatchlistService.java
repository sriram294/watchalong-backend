package com.example.movietracker.service;

import com.example.movietracker.model.Movie;
import com.example.movietracker.model.User;
import com.example.movietracker.repository.MovieRepository;
import com.example.movietracker.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class WatchlistService {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    public WatchlistService(UserRepository userRepository, MovieRepository movieRepository) {
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
    }

    public List<Movie> getWatchlist(String userEmail) {
        return findUserByEmail(userEmail).getWatchlist();
    }

    @Transactional
    public List<Movie> addMovie(String userEmail, String movieId, String title,
                                String posterPath, Integer releaseYear) {
        User user = findUserByEmail(userEmail);
        Movie movie = movieRepository.findById(movieId)
            .orElseGet(() -> movieRepository.save(new Movie(movieId, title, posterPath, releaseYear)));
        if (!user.getWatchlist().contains(movie)) {
            user.getWatchlist().add(movie);
            userRepository.save(user);
        }
        return user.getWatchlist();
    }

    @Transactional
    public List<Movie> removeMovie(String userEmail, String movieId) {
        User user = findUserByEmail(userEmail);
        movieRepository.findById(movieId).ifPresent(movie -> {
            user.getWatchlist().remove(movie);
            userRepository.save(user);
        });
        return user.getWatchlist();
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
