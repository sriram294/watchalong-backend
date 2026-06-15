package com.example.movietracker.dto;

import java.util.List;

public class GroupMovieDetailDTO {
    private String movieId;
    private String title;
    private List<String> upvotedByNames;
    private List<String> downvotedByNames;
    private List<ReviewResponse> reviews;

    public GroupMovieDetailDTO(String movieId, String title, List<String> upvotedByNames,
                               List<String> downvotedByNames, List<ReviewResponse> reviews) {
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
    public List<ReviewResponse> getReviews() { return reviews; }

    public static class ReviewResponse {
        private String authorName;
        private String content;

        public ReviewResponse(String authorName, String content) {
            this.authorName = authorName;
            this.content = content;
        }

        public String getAuthorName() { return authorName; }
        public String getContent() { return content; }
    }
}
