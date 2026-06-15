package com.example.movietracker.model;

import jakarta.persistence.*;
import java.time.Instant;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "group_movie_vote",
    uniqueConstraints = @UniqueConstraint(columnNames = {"link_id", "user_id"}))
public class Vote {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "link_id", nullable = false)
    private GroupMovieLink link;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User voter;

    private boolean upvote;

    private Instant votedAt = Instant.now();

    public Vote() {}

    public Vote(GroupMovieLink link, User voter, boolean upvote) {
        this.link = link;
        this.voter = voter;
        this.upvote = upvote;
    }

    public Long getId() { return id; }
    public GroupMovieLink getLink() { return link; }
    public User getVoter() { return voter; }
    public boolean isUpvote() { return upvote; }
    public void setUpvote(boolean upvote) { this.upvote = upvote; }
    public Instant getVotedAt() { return votedAt; }
}
