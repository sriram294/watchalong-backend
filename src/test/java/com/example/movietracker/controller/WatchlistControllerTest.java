package com.example.movietracker.controller;

import com.example.movietracker.config.JwtUtil;
import com.example.movietracker.model.Movie;
import com.example.movietracker.service.WatchlistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WatchlistController.class)
@Import(TestSecurityConfig.class)
@TestPropertySource(properties = "spring.session.store-type=none")
class WatchlistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WatchlistService watchlistService;

    private String jwtToken;
    private Movie movie1;
    private Movie movie2;

    @BeforeEach
    void setUp() {
        jwtToken = JwtUtil.generateTokenWithClaims("test@example.com", "Test User", null);
        movie1 = new Movie("tmdb-1", "Inception", "/poster1.jpg", 2010);
        movie2 = new Movie("tmdb-2", "Interstellar", "/poster2.jpg", 2014);
    }

    // --- GET /api/watchlist ---

    @Test
    void getWatchlist_withValidJwt_returnsMovieList() throws Exception {
        when(watchlistService.getWatchlist("test@example.com")).thenReturn(List.of(movie1, movie2));

        mockMvc.perform(get("/api/watchlist")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("tmdb-1"))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].id").value("tmdb-2"));
    }

    @Test
    void getWatchlist_emptyList_returnsEmptyArray() throws Exception {
        when(watchlistService.getWatchlist("test@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/api/watchlist")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getWatchlist_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(get("/api/watchlist"))
                .andExpect(status().is4xxClientError());
    }

    // --- POST /api/watchlist/add-movie ---

    @Test
    void addMovie_withAllParams_returns200AndUpdatedList() throws Exception {
        when(watchlistService.addMovie("test@example.com", "tmdb-1", "Inception", "/poster1.jpg", 2010))
                .thenReturn(List.of(movie1));

        mockMvc.perform(post("/api/watchlist/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .param("title", "Inception")
                        .param("posterPath", "/poster1.jpg")
                        .param("releaseYear", "2010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("tmdb-1"));
    }

    @Test
    void addMovie_withOptionalParamsOmitted_returns200() throws Exception {
        when(watchlistService.addMovie("test@example.com", "tmdb-1", "Inception", null, null))
                .thenReturn(List.of(movie1));

        mockMvc.perform(post("/api/watchlist/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .param("title", "Inception"))
                .andExpect(status().isOk());
    }

    @Test
    void addMovie_missingRequiredParam_returns400() throws Exception {
        mockMvc.perform(post("/api/watchlist/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("title", "Inception"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addMovie_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(post("/api/watchlist/add-movie")
                        .param("movieId", "tmdb-1")
                        .param("title", "Inception"))
                .andExpect(status().is4xxClientError());
    }

    // --- DELETE /api/watchlist/remove ---

    @Test
    void removeMovie_withValidParams_returns200AndUpdatedList() throws Exception {
        when(watchlistService.removeMovie("test@example.com", "tmdb-1")).thenReturn(List.of(movie2));

        mockMvc.perform(delete("/api/watchlist/remove")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("tmdb-2"));
    }

    @Test
    void removeMovie_missingMovieId_returns400() throws Exception {
        mockMvc.perform(delete("/api/watchlist/remove")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeMovie_serviceThrows404_returns404() throws Exception {
        when(watchlistService.removeMovie(anyString(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        mockMvc.perform(delete("/api/watchlist/remove")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void removeMovie_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(delete("/api/watchlist/remove")
                        .param("movieId", "tmdb-1"))
                .andExpect(status().is4xxClientError());
    }
}
