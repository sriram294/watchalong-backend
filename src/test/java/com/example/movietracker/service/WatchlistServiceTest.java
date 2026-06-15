package com.example.movietracker.service;

import com.example.movietracker.model.Movie;
import com.example.movietracker.model.User;
import com.example.movietracker.repository.MovieRepository;
import com.example.movietracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WatchlistServiceTest {

    @InjectMocks
    private WatchlistService watchlistService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MovieRepository movieRepository;

    private User user;
    private Movie movie;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId("user-id-1");
        user.setEmail("test@example.com");
        user.setName("Test User");

        movie = new Movie("tmdb-1", "Inception", "/poster.jpg", 2010);
    }

    @Test
    void getWatchlist_returnsUserMovies() {
        user.getWatchlist().add(movie);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        List<Movie> result = watchlistService.getWatchlist("test@example.com");

        assertThat(result).containsExactly(movie);
    }

    @Test
    void getWatchlist_emptyWatchlist_returnsEmptyList() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        List<Movie> result = watchlistService.getWatchlist("test@example.com");

        assertThat(result).isEmpty();
    }

    @Test
    void getWatchlist_userNotFound_throws404() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> watchlistService.getWatchlist("unknown@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void addMovie_newMovieNotInDb_savesMovieAndAddsToWatchlist() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.empty());
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);
        when(userRepository.save(user)).thenReturn(user);

        List<Movie> result = watchlistService.addMovie("test@example.com", "tmdb-1", "Inception", "/poster.jpg", 2010);

        assertThat(result).contains(movie);
        verify(movieRepository).save(any(Movie.class));
        verify(userRepository).save(user);
    }

    @Test
    void addMovie_movieExistsInDb_reusesExistingMovie() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.of(movie));
        when(userRepository.save(user)).thenReturn(user);

        watchlistService.addMovie("test@example.com", "tmdb-1", "Inception", null, null);

        verify(movieRepository, never()).save(any());
        verify(userRepository).save(user);
    }

    @Test
    void addMovie_movieAlreadyInWatchlist_doesNotDuplicate() {
        user.getWatchlist().add(movie);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.of(movie));

        List<Movie> result = watchlistService.addMovie("test@example.com", "tmdb-1", "Inception", null, null);

        assertThat(result).hasSize(1);
        verify(userRepository, never()).save(any());
    }

    @Test
    void addMovie_userNotFound_throws404() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> watchlistService.addMovie("unknown@example.com", "tmdb-1", "Inception", null, null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void removeMovie_removesMovieFromWatchlist() {
        user.getWatchlist().add(movie);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.of(movie));
        when(userRepository.save(user)).thenReturn(user);

        List<Movie> result = watchlistService.removeMovie("test@example.com", "tmdb-1");

        assertThat(result).isEmpty();
        verify(userRepository).save(user);
    }

    @Test
    void removeMovie_movieNotInDb_returnsWatchlistUnchanged() {
        user.getWatchlist().add(movie);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(movieRepository.findById("unknown-id")).thenReturn(Optional.empty());

        List<Movie> result = watchlistService.removeMovie("test@example.com", "unknown-id");

        assertThat(result).hasSize(1);
        verify(userRepository, never()).save(any());
    }

    @Test
    void removeMovie_movieNotInWatchlist_returnsWatchlistUnchanged() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.of(movie));
        when(userRepository.save(user)).thenReturn(user);

        List<Movie> result = watchlistService.removeMovie("test@example.com", "tmdb-1");

        assertThat(result).isEmpty();
    }
}
