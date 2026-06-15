package com.example.movietracker.controller;

import com.example.movietracker.dto.GroupMovieDetailDTO;
import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping("/create")
    public ResponseEntity<GroupEntity> createGroup(@RequestParam String name,
                                                   @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(groupService.createGroup(name, oidcUser.getEmail()));
    }

    @PostMapping("/{groupId}/invite")
    public ResponseEntity<String> inviteLink(@PathVariable Integer groupId,
                                             @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok("/join/" + groupService.getInviteCode(groupId));
    }

    @PostMapping("/{groupId}/invite/regenerate")
    public ResponseEntity<String> regenerateInvite(@PathVariable Integer groupId,
                                                   @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(groupService.regenerateInviteCode(groupId, oidcUser.getEmail()));
    }

    @PostMapping("/join")
    public ResponseEntity<String> joinByInvite(@RequestParam String inviteCode,
                                               @AuthenticationPrincipal OidcUser oidcUser) {
        groupService.joinGroup(inviteCode, oidcUser.getEmail());
        return ResponseEntity.ok("Joined");
    }

    @PostMapping(value = "/{groupId}/add-movie", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<GroupEntity> addMovie(@PathVariable Integer groupId,
                                                @RequestParam String id,
                                                @RequestParam String title,
                                                @RequestParam(required = false) String posterPath,
                                                @RequestParam(required = false) Integer releaseYear,
                                                @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(groupService.addMovie(groupId, id, title, posterPath, releaseYear, oidcUser.getEmail()));
    }

    @PostMapping("/{groupId}/vote")
    public ResponseEntity<String> vote(@PathVariable Integer groupId,
                                       @RequestParam String movieId,
                                       @RequestParam boolean upvote,
                                       @AuthenticationPrincipal OidcUser oidcUser) {
        groupService.vote(groupId, movieId, upvote, oidcUser.getEmail());
        return ResponseEntity.ok("Voted");
    }

    @PostMapping("/{groupId}/review")
    public ResponseEntity<String> review(@PathVariable Integer groupId,
                                         @RequestParam String movieId,
                                         @RequestBody String content,
                                         @AuthenticationPrincipal OidcUser oidcUser) {
        groupService.addReview(groupId, movieId, content, oidcUser.getEmail());
        return ResponseEntity.ok("Review added");
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupEntity> getGroup(@PathVariable Integer groupId,
                                                @AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(groupService.getGroup(groupId));
    }

    @GetMapping("/fetchGroups")
    public ResponseEntity<List<GroupEntity>> getGroupList(@AuthenticationPrincipal OidcUser oidcUser) {
        List<GroupEntity> groups = groupService.getUserGroups(oidcUser.getEmail());
        if (groups.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/{groupId}/movie/{movieId}")
    public ResponseEntity<GroupMovieDetailDTO> getGroupMovieDetail(@PathVariable Integer groupId,
                                                                   @PathVariable String movieId) {
        return ResponseEntity.ok(groupService.getMovieDetail(groupId, movieId));
    }
}
