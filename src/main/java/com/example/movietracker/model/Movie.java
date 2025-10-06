package com.example.movietracker.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    private String id; // TMDB id from frontend

    private String title;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private List<GroupMovieLink> groupMovieLinks = new ArrayList<>();

    @ManyToMany(mappedBy = "movies")
    @JsonBackReference
    private List<Watchlist> watchlists = new ArrayList<>();

    public Movie() {}

    public Movie(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<GroupMovieLink> getGroupMovieLinks() { return groupMovieLinks; }
    public void setGroupMovieLinks(List<GroupMovieLink> groupMovieLinks) { this.groupMovieLinks = groupMovieLinks; }
}
