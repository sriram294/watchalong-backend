package com.example.movietracker.controller;

import com.example.movietracker.model.*;
import com.example.movietracker.repository.GroupRepository;
import com.example.movietracker.repository.MovieRepository;
import com.example.movietracker.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private static final Logger logger = LoggerFactory.getLogger(GroupController.class);
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    public GroupController(GroupRepository groupRepository, UserRepository userRepository, MovieRepository movieRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<GroupEntity> createGroup(@RequestParam String name, @AuthenticationPrincipal OidcUser oidcUser) {
        // create group and add creator as member
        String inviteCode = UUID.randomUUID().toString().substring(0,8);
        GroupEntity g = new GroupEntity(name, inviteCode);

        // ensure user exists
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElseThrow();
        logger.info("Creating group '{}' with invite code '{}' by user '{}'", name, inviteCode, oidcUser.getEmail());
        g.getMembers().add(user);
        groupRepository.save(g);

        return ResponseEntity.ok(g);
    }

    @PostMapping("/{groupId}/invite")
    public ResponseEntity<String> inviteLink(@PathVariable String groupId, @AuthenticationPrincipal OidcUser oidcUser) {
        Optional<GroupEntity> g = groupRepository.findById(groupId);
        if (g.isEmpty()) return ResponseEntity.notFound().build();
        // return invite link (frontend handles join)
        return ResponseEntity.ok("/join/" + g.get().getInviteCode());
    }

    @PostMapping("/join")
    public ResponseEntity<String> joinByInvite(@RequestParam String inviteCode, @AuthenticationPrincipal OidcUser oidcUser) {
        Optional<GroupEntity> gOpt = groupRepository.findByInviteCode(inviteCode);
        if (gOpt.isEmpty()) return ResponseEntity.notFound().build();
        GroupEntity g = gOpt.get();
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElseThrow();
        if (!g.getMembers().contains(user)) {
            g.getMembers().add(user);
            groupRepository.save(g);
        }
        return ResponseEntity.ok("Joined");
    }

    @PostMapping(value = "/{groupId}/add-movie",consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<GroupEntity> addMovie(@PathVariable String groupId, @RequestParam String id,@RequestParam String title, @AuthenticationPrincipal OidcUser oidcUser) {
        GroupEntity group = groupRepository.findById(groupId).orElse(null);
        if (group == null) return ResponseEntity.notFound().build();
        logger.info("Adding movie '{}' to group '{}'", title, groupId);
        Movie managedMovie = movieRepository.findById(id).orElseGet(() -> movieRepository.save(new Movie(id, title)));
        boolean alreadyLinked = group.getGroupMovieLinks().stream()
            .anyMatch(link -> link.getMovie().getId().equals(managedMovie.getId()));
        if (!alreadyLinked) {
            GroupMovieLink link = new GroupMovieLink(group, managedMovie);
            group.getGroupMovieLinks().add(link);
            groupRepository.save(group);
        }
        return ResponseEntity.ok(group);
    }

    @PostMapping("/{groupId}/vote")
    public ResponseEntity<String> vote(@PathVariable String groupId, @RequestParam String movieId, @RequestParam boolean upvote, @AuthenticationPrincipal OidcUser oidcUser) {
        GroupEntity group = groupRepository.findById(groupId).orElse(null);
        if (group == null) return ResponseEntity.notFound().build();
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElseThrow();
        GroupMovieLink link = group.getGroupMovieLinks().stream()
            .filter(l -> l.getMovie().getId().equals(movieId)).findFirst().orElse(null);
        if (link == null) return ResponseEntity.notFound().build();
        String userId = user.getId();
        if (upvote) {
            if (!link.getUpvotedBy().contains(userId)) link.getUpvotedBy().add(userId);
            link.getDownvotedBy().remove(userId);
        } else {
            if (!link.getDownvotedBy().contains(userId)) link.getDownvotedBy().add(userId);
            link.getUpvotedBy().remove(userId);
        }
        groupRepository.save(group);
        return ResponseEntity.ok("Voted");
    }

    @PostMapping("/{groupId}/review")
    public ResponseEntity<String> review(@PathVariable String groupId, @RequestParam String movieId, @RequestBody String review, @AuthenticationPrincipal OidcUser oidcUser) {
        GroupEntity group = groupRepository.findById(groupId).orElse(null);
        if (group == null) return ResponseEntity.notFound().build();
        GroupMovieLink link = group.getGroupMovieLinks().stream()
            .filter(l -> l.getMovie().getId().equals(movieId)).findFirst().orElse(null);
        if (link == null) return ResponseEntity.notFound().build();
        link.getReviews().add(review);
        groupRepository.save(group);
        return ResponseEntity.ok("Review added");
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupEntity> getGroup(@PathVariable String groupId, @AuthenticationPrincipal OidcUser oidcUser) {
        Optional<GroupEntity> gOpt = groupRepository.findById(groupId);
        logger.info("Fetching group with ID '{}'", groupId);
        logger.debug("fetched group: {}", gOpt);
        return gOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/fetchGroups")
    public ResponseEntity<List<GroupEntity>> getGroupList(@AuthenticationPrincipal OidcUser oidcUser) {
        List<GroupEntity> gList = groupRepository.findByMembersEmail(oidcUser.getEmail());
        logger.info("Fetching groups for user '{}'", oidcUser.getEmail());
        logger.debug("fetched groups: {}", gList);
        if (gList.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(gList);
    }

    @GetMapping("/{groupId}/movie/{movieId}")
    public ResponseEntity<GroupMovieDetailDTO> getGroupMovieDetail(@PathVariable String groupId, @PathVariable String movieId) {
        GroupEntity group = groupRepository.findById(groupId).orElse(null);
        if (group == null) return ResponseEntity.notFound().build();
        GroupMovieLink link = group.getGroupMovieLinks().stream()
            .filter(l -> l.getMovie().getId().equals(movieId)).findFirst().orElse(null);
        if (link == null) return ResponseEntity.notFound().build();
        // Map user IDs to names
        List<String> upvotedByNames = link.getUpvotedBy().stream()
            .map(uid -> userRepository.findById(uid).map(User::getName).orElse(uid))
            .toList();
        List<String> downvotedByNames = link.getDownvotedBy().stream()
            .map(uid -> userRepository.findById(uid).map(User::getName).orElse(uid))
            .toList();
        GroupMovieDetailDTO dto = new GroupMovieDetailDTO(
            link.getMovie().getId(),
            link.getMovie().getTitle(),
            upvotedByNames,
            downvotedByNames,
            link.getReviews()
        );
        return ResponseEntity.ok(dto);
    }

}
