package com.example.movietracker.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "group_movie_link")
public class GroupMovieLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_id")
    @JsonBackReference
    private GroupEntity group;

    @ManyToOne
    @JoinColumn(name = "movie_id")
    @JsonManagedReference
    private Movie movie;

    @ElementCollection
    @CollectionTable(name = "group_movie_upvoted_by", joinColumns = @JoinColumn(name = "group_movie_link_id"))
    private List<String> upvotedBy = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "group_movie_downvoted_by", joinColumns = @JoinColumn(name = "group_movie_link_id"))
    private List<String> downvotedBy = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "group_movie_reviews", joinColumns = @JoinColumn(name = "group_movie_link_id"))
    private List<String> reviews = new ArrayList<>();

    public GroupMovieLink() {}

    public GroupMovieLink(GroupEntity group, Movie movie) {
        this.group = group;
        this.movie = movie;
    }

    public Long getId() { return id; }
    public GroupEntity getGroup() { return group; }
    public void setGroup(GroupEntity group) { this.group = group; }
    public Movie getMovie() { return movie; }
    public void setMovie(Movie movie) { this.movie = movie; }
    public List<String> getUpvotedBy() { return upvotedBy; }
    public void setUpvotedBy(List<String> upvotedBy) { this.upvotedBy = upvotedBy; }
    public List<String> getDownvotedBy() { return downvotedBy; }
    public void setDownvotedBy(List<String> downvotedBy) { this.downvotedBy = downvotedBy; }
    public List<String> getReviews() { return reviews; }
    public void setReviews(List<String> reviews) { this.reviews = reviews; }
}
