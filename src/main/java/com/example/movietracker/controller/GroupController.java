package com.example.movietracker.controller;

import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.model.Movie;
import com.example.movietracker.model.User;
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
    public ResponseEntity<String> joinByInvite(@RequestParam String code, @AuthenticationPrincipal OidcUser oidcUser) {
        Optional<GroupEntity> gOpt = groupRepository.findByInviteCode(code);
        if (gOpt.isEmpty()) return ResponseEntity.notFound().build();
        GroupEntity g = gOpt.get();
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElseThrow();
        if (!g.getMembers().contains(user)) {
            g.getMembers().add(user);
            groupRepository.save(g);
        }
        return ResponseEntity.ok("Joined");
    }

    @PostMapping("/{groupId}/add-movie")
public ResponseEntity<GroupEntity> addMovie(@PathVariable String groupId, @RequestBody Movie movie, @AuthenticationPrincipal OidcUser oidcUser) {
            GroupEntity group = groupRepository.findById(groupId).orElse(null);
            if (group == null) return ResponseEntity.notFound().build();

            logger.info("Adding movie '{}' to group '{}'", movie.getTitle(), groupId);

            Movie managedMovie = movieRepository.findById(movie.getId()).orElseGet(() -> movieRepository.save(movie));

            if (group.getMovies().stream().noneMatch(m -> m.getId().equals(managedMovie.getId()))) {
                group.getMovies().add(managedMovie);
                groupRepository.save(group);
            }

            return ResponseEntity.ok(group);
        }
    @PostMapping("/{groupId}/vote")
    public ResponseEntity<String> vote(@PathVariable String groupId, @RequestParam String movieId, @RequestParam boolean upvote, @AuthenticationPrincipal OidcUser oidcUser) {
        Optional<GroupEntity> gOpt = groupRepository.findById(groupId);
        if (gOpt.isEmpty()) return ResponseEntity.notFound().build();
        GroupEntity g = gOpt.get();
        Optional<Movie> mOpt = g.getMovies().stream().filter(m -> m.getId().equals(movieId)).findFirst();
        if (mOpt.isEmpty()) return ResponseEntity.notFound().build();
        Movie m = mOpt.get();
        m.setVotes(m.getVotes() + (upvote ? 1 : -1));
        groupRepository.save(g);
        return ResponseEntity.ok("Voted");
    }

    @PostMapping("/{groupId}/review")
    public ResponseEntity<String> review(@PathVariable String groupId, @RequestParam String movieId, @RequestBody String review, @AuthenticationPrincipal OidcUser oidcUser) {
        Optional<GroupEntity> gOpt = groupRepository.findById(groupId);
        if (gOpt.isEmpty()) return ResponseEntity.notFound().build();
        GroupEntity g = gOpt.get();
        Optional<Movie> mOpt = g.getMovies().stream().filter(m -> m.getId().equals(movieId)).findFirst();
        if (mOpt.isEmpty()) return ResponseEntity.notFound().build();
        Movie m = mOpt.get();
        m.getReviews().add(review);
        groupRepository.save(g);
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


}
