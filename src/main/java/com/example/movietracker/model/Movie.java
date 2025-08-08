package com.example.movietracker.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    private String id = UUID.randomUUID().toString();

    private String title;

    private String posterUrl;

    private int votes = 0;

    @ElementCollection
    private List<String> reviews = new ArrayList<>();

    public Movie() {}

    public Movie(String title, String posterUrl) {
        this.title = title;
        this.posterUrl = posterUrl;
    }

    // getters and setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public int getVotes() { return votes; }
    public void setVotes(int votes) { this.votes = votes; }
    public List<String> getReviews() { return reviews; }
    public void setReviews(List<String> reviews) { this.reviews = reviews; }
}
