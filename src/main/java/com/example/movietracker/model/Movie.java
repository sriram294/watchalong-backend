package com.example.movietracker.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    private String id; // TMDB id from frontend

    private String title;
    private String posterPath;
    private Integer releaseYear;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private List<GroupMovieLink> groupMovieLinks = new ArrayList<>();

    public Movie() {}

    public Movie(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public Movie(String id, String title, String posterPath, Integer releaseYear) {
        this.id = id;
        this.title = title;
        this.posterPath = posterPath;
        this.releaseYear = releaseYear;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }
    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }
    public List<GroupMovieLink> getGroupMovieLinks() { return groupMovieLinks; }
    public void setGroupMovieLinks(List<GroupMovieLink> groupMovieLinks) { this.groupMovieLinks = groupMovieLinks; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movie m)) return false;
        return id != null && id.equals(m.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}
