package com.example.movietracker.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "watchlist")
public class Watchlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String movieTitle;
    private String movieId;

    @ElementCollection
    private List<String> movieIds=new ArrayList<>();  // TMDB ID or internal ID
    private String userEmail; // associate watchlist with a user

    public Watchlist() {}

    public Watchlist(String movieTitle, List<String> movieIds, String userEmail) {
        this.movieTitle = movieTitle;
        this.movieIds = movieIds;
        this.userEmail = userEmail;
    }

    public Long getId() {
        return id;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public List<String> getMovieIds() {
        return movieIds;
    }

    public void setMovieIds(String movieId) {
        movieIds.add(movieId);
    }

    public void setMovieIds(List<String> movieIds) {
        this.movieIds = movieIds;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Watchlist)) return false;
        Watchlist that = (Watchlist) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
