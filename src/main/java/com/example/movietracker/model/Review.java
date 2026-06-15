package com.example.movietracker.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.Instant;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "group_movie_reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "link_id", nullable = false)
    @JsonBackReference
    private GroupMovieLink link;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(length = 2000)
    private String content;

    private Instant createdAt = Instant.now();

    public Review() {}

    public Review(GroupMovieLink link, User author, String content) {
        this.link = link;
        this.author = author;
        this.content = content;
    }

    public Long getId() { return id; }
    public GroupMovieLink getLink() { return link; }
    public void setLink(GroupMovieLink link) { this.link = link; }
    public User getAuthor() { return author; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
