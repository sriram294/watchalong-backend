package com.example.movietracker.controller;

import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.model.Movie;
import com.example.movietracker.model.User;
import com.example.movietracker.repository.GroupRepository;
import com.example.movietracker.repository.UserRepository;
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

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public GroupController(GroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<GroupEntity> createGroup(@RequestParam String name, @AuthenticationPrincipal OidcUser oidcUser) {
        // create group and add creator as member
        String inviteCode = UUID.randomUUID().toString().substring(0,8);
        GroupEntity g = new GroupEntity(name, inviteCode);

        // ensure user exists
        User user = userRepository.findByEmail(oidcUser.getEmail()).orElseThrow();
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
        Optional<GroupEntity> gOpt = groupRepository.findById(groupId);
        if (gOpt.isEmpty()) return ResponseEntity.notFound().build();
        GroupEntity g = gOpt.get();
        // simple add; in real app check duplicates
        g.getMovies().add(movie);
        groupRepository.save(g);
        return ResponseEntity.ok(g);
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
        if (gOpt.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(gOpt.get());
    }

    @GetMapping("/fetchGroups")
    public ResponseEntity<List<GroupEntity>> getGroupList(@AuthenticationPrincipal OidcUser oidcUser) {
        List<GroupEntity> gList = groupRepository.findByMembersEmail(oidcUser.getEmail());
        if (gList.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(gList);
    }


}
