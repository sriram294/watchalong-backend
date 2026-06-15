package com.example.movietracker.service;

import com.example.movietracker.dto.GroupMovieDetailDTO;
import com.example.movietracker.model.*;
import com.example.movietracker.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GroupService {

    private static final Logger logger = LoggerFactory.getLogger(GroupService.class);

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final VoteRepository voteRepository;
    private final ReviewRepository reviewRepository;

    public GroupService(GroupRepository groupRepository, UserRepository userRepository,
                        MovieRepository movieRepository, VoteRepository voteRepository,
                        ReviewRepository reviewRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.voteRepository = voteRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public GroupEntity createGroup(String name, String userEmail) {
        User user = findUserByEmail(userEmail);
        String inviteCode = UUID.randomUUID().toString().substring(0, 8);
        GroupEntity g = new GroupEntity(name, inviteCode);
        g.setCreatedBy(user);
        g.getMembers().add(user);
        logger.info("Creating group '{}' with invite code '{}' by user '{}'", name, inviteCode, userEmail);
        return groupRepository.save(g);
    }

    public String getInviteCode(Integer groupId) {
        GroupEntity group = findGroup(groupId);
        return group.getInviteCode();
    }

    @Transactional
    public String regenerateInviteCode(Integer groupId, String userEmail) {
        GroupEntity group = findGroup(groupId);
        User user = findUserByEmail(userEmail);
        if (!group.getCreatedBy().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the group creator can regenerate the invite code");
        }
        String newCode = UUID.randomUUID().toString().substring(0, 8);
        group.setInviteCode(newCode);
        groupRepository.save(group);
        logger.info("Regenerated invite code for group '{}' by user '{}'", groupId, userEmail);
        return newCode;
    }

    @Transactional
    public void joinGroup(String inviteCode, String userEmail) {
        GroupEntity group = groupRepository.findByInviteCode(inviteCode)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid invite code"));
        User user = findUserByEmail(userEmail);
        if (!group.getMembers().contains(user)) {
            group.getMembers().add(user);
            groupRepository.save(group);
        }
    }

    @Transactional
    public GroupEntity addMovie(Integer groupId, String movieId, String title,
                                String posterPath, Integer releaseYear, String userEmail) {
        GroupEntity group = findGroup(groupId);
        User user = findUserByEmail(userEmail);
        assertMember(group, user);

        Movie movie = movieRepository.findById(movieId)
            .orElseGet(() -> movieRepository.save(new Movie(movieId, title, posterPath, releaseYear)));

        boolean alreadyLinked = group.getGroupMovieLinks().stream()
            .anyMatch(link -> link.getMovie().getId().equals(movie.getId()));
        if (!alreadyLinked) {
            GroupMovieLink link = new GroupMovieLink(group, movie, user);
            group.getGroupMovieLinks().add(link);
            groupRepository.save(group);
            logger.info("Movie '{}' added to group '{}' by '{}'", title, groupId, userEmail);
        }
        return group;
    }

    @Transactional
    public void vote(Integer groupId, String movieId, boolean upvote, String userEmail) {
        GroupEntity group = findGroup(groupId);
        User user = findUserByEmail(userEmail);
        assertMember(group, user);

        GroupMovieLink link = findLink(group, movieId);
        Optional<Vote> existing = voteRepository.findByLinkAndVoter(link, user);
        if (existing.isPresent()) {
            existing.get().setUpvote(upvote);
            voteRepository.save(existing.get());
        } else {
            voteRepository.save(new Vote(link, user, upvote));
        }
    }

    @Transactional
    public void addReview(Integer groupId, String movieId, String content, String userEmail) {
        GroupEntity group = findGroup(groupId);
        User user = findUserByEmail(userEmail);
        assertMember(group, user);

        GroupMovieLink link = findLink(group, movieId);
        Review review = new Review(link, user, content);
        reviewRepository.save(review);
    }

    public GroupEntity getGroup(Integer groupId) {
        return findGroup(groupId);
    }

    public List<GroupEntity> getUserGroups(String userEmail) {
        return groupRepository.findByMembersEmail(userEmail);
    }

    public GroupMovieDetailDTO getMovieDetail(Integer groupId, String movieId) {
        GroupEntity group = findGroup(groupId);
        GroupMovieLink link = findLink(group, movieId);

        List<String> upvotedByNames = link.getVotes().stream()
            .filter(Vote::isUpvote)
            .map(v -> v.getVoter().getName())
            .toList();
        List<String> downvotedByNames = link.getVotes().stream()
            .filter(v -> !v.isUpvote())
            .map(v -> v.getVoter().getName())
            .toList();
        List<GroupMovieDetailDTO.ReviewResponse> reviews = link.getReviews().stream()
            .map(r -> new GroupMovieDetailDTO.ReviewResponse(r.getAuthor().getName(), r.getContent()))
            .toList();

        return new GroupMovieDetailDTO(
            link.getMovie().getId(),
            link.getMovie().getTitle(),
            upvotedByNames,
            downvotedByNames,
            reviews
        );
    }

    // --- helpers ---

    private GroupEntity findGroup(Integer groupId) {
        return groupRepository.findById(groupId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private GroupMovieLink findLink(GroupEntity group, String movieId) {
        return group.getGroupMovieLinks().stream()
            .filter(l -> l.getMovie().getId().equals(movieId))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not in group"));
    }

    private void assertMember(GroupEntity group, User user) {
        boolean isMember = group.getMembers().stream()
            .anyMatch(m -> m.getId().equals(user.getId()));
        if (!isMember) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a member of this group");
        }
    }
}
