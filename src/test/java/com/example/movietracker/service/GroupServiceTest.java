package com.example.movietracker.service;

import com.example.movietracker.dto.GroupMovieDetailDTO;
import com.example.movietracker.model.*;
import com.example.movietracker.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @InjectMocks
    private GroupService groupService;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private ReviewRepository reviewRepository;

    private User creator;
    private User member;
    private User nonMember;
    private GroupEntity group;
    private Movie movie;
    private GroupMovieLink link;

    @BeforeEach
    void setUp() {
        creator = new User();
        creator.setId("creator-id");
        creator.setEmail("creator@example.com");
        creator.setName("Creator");

        member = new User();
        member.setId("member-id");
        member.setEmail("member@example.com");
        member.setName("Member");

        nonMember = new User();
        nonMember.setId("nonmember-id");
        nonMember.setEmail("nonmember@example.com");
        nonMember.setName("NonMember");

        group = new GroupEntity("Test Group", "abc12345");
        group.setCreatedBy(creator);
        group.getMembers().add(creator);
        group.getMembers().add(member);

        movie = new Movie("tmdb-1", "Inception", "/poster.jpg", 2010);

        link = new GroupMovieLink(group, movie, creator);
        group.getGroupMovieLinks().add(link);
    }

    // --- createGroup ---

    @Test
    void createGroup_createsGroupWithCreatorAsMemberAndInviteCode() {
        when(userRepository.findByEmail("creator@example.com")).thenReturn(Optional.of(creator));
        when(groupRepository.save(any(GroupEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        GroupEntity result = groupService.createGroup("Test Group", "creator@example.com");

        assertThat(result.getName()).isEqualTo("Test Group");
        assertThat(result.getCreatedBy()).isEqualTo(creator);
        assertThat(result.getMembers()).contains(creator);
        assertThat(result.getInviteCode()).hasSize(8);
    }

    @Test
    void createGroup_userNotFound_throws404() {
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.createGroup("Test", "ghost@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }

    // --- getInviteCode ---

    @Test
    void getInviteCode_returnsExistingCode() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));

        String code = groupService.getInviteCode(1);

        assertThat(code).isEqualTo("abc12345");
    }

    @Test
    void getInviteCode_groupNotFound_throws404() {
        when(groupRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.getInviteCode(99))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }

    // --- regenerateInviteCode ---

    @Test
    void regenerateInviteCode_byCreator_returnsNewEightCharCode() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("creator@example.com")).thenReturn(Optional.of(creator));
        when(groupRepository.save(group)).thenReturn(group);

        String newCode = groupService.regenerateInviteCode(1, "creator@example.com");

        assertThat(newCode).hasSize(8);
        assertThat(newCode).isNotEqualTo("abc12345");
        assertThat(group.getInviteCode()).isEqualTo(newCode);
    }

    @Test
    void regenerateInviteCode_byNonCreator_throws403() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> groupService.regenerateInviteCode(1, "member@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(403);
    }

    // --- joinGroup ---

    @Test
    void joinGroup_validCode_addsNewMemberToGroup() {
        when(groupRepository.findByInviteCode("abc12345")).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("nonmember@example.com")).thenReturn(Optional.of(nonMember));
        when(groupRepository.save(group)).thenReturn(group);

        groupService.joinGroup("abc12345", "nonmember@example.com");

        assertThat(group.getMembers()).contains(nonMember);
        verify(groupRepository).save(group);
    }

    @Test
    void joinGroup_alreadyMember_doesNotAddDuplicate() {
        when(groupRepository.findByInviteCode("abc12345")).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));

        groupService.joinGroup("abc12345", "member@example.com");

        verify(groupRepository, never()).save(any());
        assertThat(group.getMembers()).filteredOn(u -> u.getId().equals("member-id")).hasSize(1);
    }

    @Test
    void joinGroup_invalidCode_throws404() {
        when(groupRepository.findByInviteCode("badcode")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.joinGroup("badcode", "creator@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }

    // --- addMovie ---

    @Test
    void addMovie_byMember_newMovie_createsLinkAndSavesGroup() {
        GroupEntity freshGroup = new GroupEntity("Fresh Group", "code1234");
        freshGroup.setCreatedBy(creator);
        freshGroup.getMembers().add(creator);

        Movie newMovie = new Movie("tmdb-2", "Interstellar", null, 2014);
        when(groupRepository.findById(2)).thenReturn(Optional.of(freshGroup));
        when(userRepository.findByEmail("creator@example.com")).thenReturn(Optional.of(creator));
        when(movieRepository.findById("tmdb-2")).thenReturn(Optional.empty());
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);
        when(groupRepository.save(freshGroup)).thenReturn(freshGroup);

        GroupEntity result = groupService.addMovie(2, "tmdb-2", "Interstellar", null, 2014, "creator@example.com");

        assertThat(result.getGroupMovieLinks()).hasSize(1);
        verify(groupRepository).save(freshGroup);
    }

    @Test
    void addMovie_movieExistsInDb_reusesExistingMovieObject() {
        GroupEntity freshGroup = new GroupEntity("Fresh Group", "code1234");
        freshGroup.setCreatedBy(creator);
        freshGroup.getMembers().add(creator);

        when(groupRepository.findById(2)).thenReturn(Optional.of(freshGroup));
        when(userRepository.findByEmail("creator@example.com")).thenReturn(Optional.of(creator));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.of(movie));
        when(groupRepository.save(freshGroup)).thenReturn(freshGroup);

        groupService.addMovie(2, "tmdb-1", "Inception", null, null, "creator@example.com");

        verify(movieRepository, never()).save(any());
    }

    @Test
    void addMovie_movieAlreadyInGroup_doesNotCreateDuplicateLink() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(movieRepository.findById("tmdb-1")).thenReturn(Optional.of(movie));

        GroupEntity result = groupService.addMovie(1, "tmdb-1", "Inception", null, null, "member@example.com");

        assertThat(result.getGroupMovieLinks()).hasSize(1);
        verify(groupRepository, never()).save(any());
    }

    @Test
    void addMovie_byNonMember_throws403() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("nonmember@example.com")).thenReturn(Optional.of(nonMember));

        assertThatThrownBy(() -> groupService.addMovie(1, "tmdb-1", "Inception", null, null, "nonmember@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(403);
    }

    // --- vote ---

    @Test
    void vote_newUpvote_savesVote() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(voteRepository.findByLinkAndVoter(link, member)).thenReturn(Optional.empty());

        groupService.vote(1, "tmdb-1", true, "member@example.com");

        ArgumentCaptor<Vote> captor = ArgumentCaptor.forClass(Vote.class);
        verify(voteRepository).save(captor.capture());
        assertThat(captor.getValue().isUpvote()).isTrue();
        assertThat(captor.getValue().getVoter()).isEqualTo(member);
    }

    @Test
    void vote_newDownvote_savesVote() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(voteRepository.findByLinkAndVoter(link, member)).thenReturn(Optional.empty());

        groupService.vote(1, "tmdb-1", false, "member@example.com");

        ArgumentCaptor<Vote> captor = ArgumentCaptor.forClass(Vote.class);
        verify(voteRepository).save(captor.capture());
        assertThat(captor.getValue().isUpvote()).isFalse();
    }

    @Test
    void vote_existingVote_updatesUpvoteFlag() {
        Vote existingVote = new Vote(link, member, true);
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(voteRepository.findByLinkAndVoter(link, member)).thenReturn(Optional.of(existingVote));

        groupService.vote(1, "tmdb-1", false, "member@example.com");

        assertThat(existingVote.isUpvote()).isFalse();
        verify(voteRepository).save(existingVote);
    }

    @Test
    void vote_byNonMember_throws403() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("nonmember@example.com")).thenReturn(Optional.of(nonMember));

        assertThatThrownBy(() -> groupService.vote(1, "tmdb-1", true, "nonmember@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(403);
    }

    @Test
    void vote_movieNotInGroup_throws404() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> groupService.vote(1, "tmdb-99", true, "member@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }

    // --- addReview ---

    @Test
    void addReview_byMember_savesReviewWithCorrectContent() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));

        groupService.addReview(1, "tmdb-1", "Amazing film!", "member@example.com");

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(captor.capture());
        assertThat(captor.getValue().getContent()).isEqualTo("Amazing film!");
        assertThat(captor.getValue().getAuthor()).isEqualTo(member);
    }

    @Test
    void addReview_byNonMember_throws403() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("nonmember@example.com")).thenReturn(Optional.of(nonMember));

        assertThatThrownBy(() -> groupService.addReview(1, "tmdb-1", "Cool!", "nonmember@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(403);
    }

    @Test
    void addReview_movieNotInGroup_throws404() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> groupService.addReview(1, "tmdb-99", "Cool!", "member@example.com"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }

    // --- getGroup ---

    @Test
    void getGroup_existingGroup_returnsGroup() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));

        GroupEntity result = groupService.getGroup(1);

        assertThat(result).isEqualTo(group);
    }

    @Test
    void getGroup_notFound_throws404() {
        when(groupRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.getGroup(99))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }

    // --- getUserGroups ---

    @Test
    void getUserGroups_returnsGroupsForUser() {
        when(groupRepository.findByMembersEmail("member@example.com")).thenReturn(List.of(group));

        List<GroupEntity> result = groupService.getUserGroups("member@example.com");

        assertThat(result).containsExactly(group);
    }

    @Test
    void getUserGroups_noGroups_returnsEmptyList() {
        when(groupRepository.findByMembersEmail("lonely@example.com")).thenReturn(List.of());

        List<GroupEntity> result = groupService.getUserGroups("lonely@example.com");

        assertThat(result).isEmpty();
    }

    // --- getMovieDetail ---

    @Test
    void getMovieDetail_returnsCorrectDTO() {
        User upvoter = new User();
        upvoter.setId("upvoter-id");
        upvoter.setName("Upvoter");

        Vote upvote = new Vote(link, upvoter, true);
        Vote downvote = new Vote(link, member, false);
        link.getVotes().add(upvote);
        link.getVotes().add(downvote);

        Review review = new Review(link, creator, "Top notch!");
        link.getReviews().add(review);

        when(groupRepository.findById(1)).thenReturn(Optional.of(group));

        GroupMovieDetailDTO dto = groupService.getMovieDetail(1, "tmdb-1");

        assertThat(dto.getMovieId()).isEqualTo("tmdb-1");
        assertThat(dto.getTitle()).isEqualTo("Inception");
        assertThat(dto.getUpvotedByNames()).containsExactly("Upvoter");
        assertThat(dto.getDownvotedByNames()).containsExactly("Member");
        assertThat(dto.getReviews()).hasSize(1);
        assertThat(dto.getReviews().get(0).getContent()).isEqualTo("Top notch!");
        assertThat(dto.getReviews().get(0).getAuthorName()).isEqualTo("Creator");
    }

    @Test
    void getMovieDetail_noVotesOrReviews_returnsEmptyLists() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));

        GroupMovieDetailDTO dto = groupService.getMovieDetail(1, "tmdb-1");

        assertThat(dto.getUpvotedByNames()).isEmpty();
        assertThat(dto.getDownvotedByNames()).isEmpty();
        assertThat(dto.getReviews()).isEmpty();
    }

    @Test
    void getMovieDetail_movieNotInGroup_throws404() {
        when(groupRepository.findById(1)).thenReturn(Optional.of(group));

        assertThatThrownBy(() -> groupService.getMovieDetail(1, "tmdb-99"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode().value())
                .isEqualTo(404);
    }
}
