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


    @ElementCollection
    private List<String> movieIds=new ArrayList<>();  // TMDB ID or internal ID
    private String userEmail; // associate watchlist with a user

    public Watchlist() {}

    public Watchlist(List<String> movieIds, String userEmail) {
        this.movieIds = movieIds;
        this.userEmail = userEmail;
    }

    public List<String> getMovieIds() {
        return movieIds;
    }

    public void setMovieIds(List<String> movieIds) {
        this.movieIds = movieIds;
    }



    public Long getId() {
        return id;
    }



    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public void addMovie(String movieId) {
        if (!movieIds.contains(movieId)) {
            movieIds.add(movieId);
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }


    public void removeMovie(String movieId) {
        movieIds.remove(movieId);
    }
}
