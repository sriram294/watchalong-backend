package com.example.movietracker.model;

import java.util.List;

public class GroupMovieDetailDTO {
    private String movieId;
    private String title;
    private List<String> upvotedByNames;
    private List<String> downvotedByNames;
    private List<String> reviews;

    public GroupMovieDetailDTO(String movieId, String title, List<String> upvotedByNames, List<String> downvotedByNames, List<String> reviews) {
        this.movieId = movieId;
        this.title = title;
        this.upvotedByNames = upvotedByNames;
        this.downvotedByNames = downvotedByNames;
        this.reviews = reviews;
    }

    public String getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public List<String> getUpvotedByNames() { return upvotedByNames; }
    public List<String> getDownvotedByNames() { return downvotedByNames; }
    public List<String> getReviews() { return reviews; }
}

