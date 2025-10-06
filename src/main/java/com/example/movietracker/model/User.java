package com.example.movietracker.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    private String id = UUID.randomUUID().toString();

    @Column(unique = true, nullable = false)
    private String email;

    private String name;

    @ManyToMany(mappedBy = "members")
    @JsonBackReference
    private List<GroupEntity> groups = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private List<Watchlist> watchlists = new ArrayList<>();

    // getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<GroupEntity> getGroups() { return groups; }
    public void setGroups(List<GroupEntity> groups) { this.groups = groups; }
    public List<Watchlist> getWatchlists() { return watchlists; }
    public void setWatchlists(List<Watchlist> watchlists) { this.watchlists = watchlists; }
}
