package com.example.movietracker.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static jakarta.persistence.GenerationType.SEQUENCE;

@Entity
@Table(name = "groups")
public class GroupEntity {
    @Id
    @GeneratedValue(strategy=SEQUENCE)
    private Integer id;

    private String name;

    private String inviteCode;

    @ManyToMany
    @JsonManagedReference
    @JoinTable(
        name = "group_members",
        joinColumns = @JoinColumn(name = "group_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> members = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<GroupMovieLink> groupMovieLinks = new ArrayList<>();

    public GroupEntity() {
    }

    public GroupEntity(String name, String inviteCode) {

        this.name = name;
        this.inviteCode = inviteCode;
    }

    // getters and setters
    public Integer getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public List<User> getMembers() { return members; }
    public void setMembers(List<User> members) { this.members = members; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public List<GroupMovieLink> getGroupMovieLinks() { return groupMovieLinks; }
    public void setGroupMovieLinks(List<GroupMovieLink> groupMovieLinks) { this.groupMovieLinks = groupMovieLinks; }
}
