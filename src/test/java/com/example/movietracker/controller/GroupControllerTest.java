package com.example.movietracker.controller;

import com.example.movietracker.config.JwtUtil;
import com.example.movietracker.dto.GroupMovieDetailDTO;
import com.example.movietracker.model.GroupEntity;
import com.example.movietracker.model.User;
import com.example.movietracker.service.GroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GroupController.class)
@Import(TestSecurityConfig.class)
@TestPropertySource(properties = "spring.session.store-type=none")
class GroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GroupService groupService;

    private String jwtToken;
    private GroupEntity group;
    private User creator;

    @BeforeEach
    void setUp() {
        jwtToken = JwtUtil.generateTokenWithClaims("test@example.com", "Test User", null);

        creator = new User();
        creator.setId("creator-id");
        creator.setEmail("test@example.com");
        creator.setName("Test User");

        group = new GroupEntity("Movie Night", "abc12345");
        group.setCreatedBy(creator);
        group.getMembers().add(creator);
    }

    // --- POST /api/groups/create ---

    @Test
    void createGroup_withValidName_returns200AndGroup() throws Exception {
        when(groupService.createGroup(eq("Movie Night"), eq("test@example.com"))).thenReturn(group);

        mockMvc.perform(post("/api/groups/create")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("name", "Movie Night"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Movie Night"))
                .andExpect(jsonPath("$.inviteCode").value("abc12345"));
    }

    @Test
    void createGroup_missingName_returns400() throws Exception {
        mockMvc.perform(post("/api/groups/create")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createGroup_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(post("/api/groups/create")
                        .param("name", "Movie Night"))
                .andExpect(status().is4xxClientError());
    }

    // --- POST /api/groups/{groupId}/invite ---

    @Test
    void inviteLink_withValidGroupId_returnsInvitePath() throws Exception {
        when(groupService.getInviteCode(1)).thenReturn("abc12345");

        mockMvc.perform(post("/api/groups/1/invite")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("/join/abc12345"));
    }

    @Test
    void inviteLink_groupNotFound_returns404() throws Exception {
        when(groupService.getInviteCode(99))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        mockMvc.perform(post("/api/groups/99/invite")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound());
    }

    // --- POST /api/groups/{groupId}/invite/regenerate ---

    @Test
    void regenerateInvite_byCreator_returnsNewCode() throws Exception {
        when(groupService.regenerateInviteCode(eq(1), eq("test@example.com"))).thenReturn("newcode9");

        mockMvc.perform(post("/api/groups/1/invite/regenerate")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("newcode9"));
    }

    @Test
    void regenerateInvite_byNonCreator_returns403() throws Exception {
        when(groupService.regenerateInviteCode(anyInt(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the group creator can regenerate the invite code"));

        mockMvc.perform(post("/api/groups/1/invite/regenerate")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isForbidden());
    }

    // --- POST /api/groups/join ---

    @Test
    void joinByInvite_withValidCode_returns200Joined() throws Exception {
        doNothing().when(groupService).joinGroup(eq("abc12345"), eq("test@example.com"));

        mockMvc.perform(post("/api/groups/join")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("inviteCode", "abc12345"))
                .andExpect(status().isOk())
                .andExpect(content().string("Joined"));
    }

    @Test
    void joinByInvite_invalidCode_returns404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid invite code"))
                .when(groupService).joinGroup(anyString(), anyString());

        mockMvc.perform(post("/api/groups/join")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("inviteCode", "badcode"))
                .andExpect(status().isNotFound());
    }

    @Test
    void joinByInvite_missingCode_returns400() throws Exception {
        mockMvc.perform(post("/api/groups/join")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isBadRequest());
    }

    // --- POST /api/groups/{groupId}/add-movie ---

    @Test
    void addMovie_byMember_withAllParams_returns200AndGroup() throws Exception {
        when(groupService.addMovie(eq(1), eq("tmdb-1"), eq("Inception"), eq("/poster.jpg"), eq(2010), eq("test@example.com")))
                .thenReturn(group);

        mockMvc.perform(post("/api/groups/1/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", "tmdb-1")
                        .param("title", "Inception")
                        .param("posterPath", "/poster.jpg")
                        .param("releaseYear", "2010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Movie Night"));
    }

    @Test
    void addMovie_withOptionalParamsOmitted_returns200() throws Exception {
        when(groupService.addMovie(eq(1), eq("tmdb-1"), eq("Inception"), isNull(), isNull(), eq("test@example.com")))
                .thenReturn(group);

        mockMvc.perform(post("/api/groups/1/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", "tmdb-1")
                        .param("title", "Inception"))
                .andExpect(status().isOk());
    }

    @Test
    void addMovie_byNonMember_returns403() throws Exception {
        when(groupService.addMovie(anyInt(), anyString(), anyString(), any(), any(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a member of this group"));

        mockMvc.perform(post("/api/groups/1/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", "tmdb-1")
                        .param("title", "Inception"))
                .andExpect(status().isForbidden());
    }

    @Test
    void addMovie_missingRequiredParam_returns400() throws Exception {
        mockMvc.perform(post("/api/groups/1/add-movie")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("title", "Inception"))
                .andExpect(status().isBadRequest());
    }

    // --- POST /api/groups/{groupId}/vote ---

    @Test
    void vote_upvote_returns200Voted() throws Exception {
        doNothing().when(groupService).vote(eq(1), eq("tmdb-1"), eq(true), eq("test@example.com"));

        mockMvc.perform(post("/api/groups/1/vote")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .param("upvote", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string("Voted"));
    }

    @Test
    void vote_downvote_returns200Voted() throws Exception {
        doNothing().when(groupService).vote(eq(1), eq("tmdb-1"), eq(false), eq("test@example.com"));

        mockMvc.perform(post("/api/groups/1/vote")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .param("upvote", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string("Voted"));
    }

    @Test
    void vote_byNonMember_returns403() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a member of this group"))
                .when(groupService).vote(anyInt(), anyString(), anyBoolean(), anyString());

        mockMvc.perform(post("/api/groups/1/vote")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .param("upvote", "true"))
                .andExpect(status().isForbidden());
    }

    @Test
    void vote_movieNotInGroup_returns404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not in group"))
                .when(groupService).vote(anyInt(), anyString(), anyBoolean(), anyString());

        mockMvc.perform(post("/api/groups/1/vote")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-99")
                        .param("upvote", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void vote_missingParams_returns400() throws Exception {
        mockMvc.perform(post("/api/groups/1/vote")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1"))
                .andExpect(status().isBadRequest());
    }

    // --- POST /api/groups/{groupId}/review ---

    @Test
    void review_byMember_returns200ReviewAdded() throws Exception {
        doNothing().when(groupService).addReview(eq(1), eq("tmdb-1"), eq("Brilliant film!"), eq("test@example.com"));

        mockMvc.perform(post("/api/groups/1/review")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Brilliant film!"))
                .andExpect(status().isOk())
                .andExpect(content().string("Review added"));
    }

    @Test
    void review_byNonMember_returns403() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a member of this group"))
                .when(groupService).addReview(anyInt(), anyString(), anyString(), anyString());

        mockMvc.perform(post("/api/groups/1/review")
                        .header("Authorization", "Bearer " + jwtToken)
                        .param("movieId", "tmdb-1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Brilliant film!"))
                .andExpect(status().isForbidden());
    }

    // --- GET /api/groups/{groupId} ---

    @Test
    void getGroup_existingGroup_returns200AndGroup() throws Exception {
        when(groupService.getGroup(1)).thenReturn(group);

        mockMvc.perform(get("/api/groups/1")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Movie Night"))
                .andExpect(jsonPath("$.inviteCode").value("abc12345"));
    }

    @Test
    void getGroup_notFound_returns404() throws Exception {
        when(groupService.getGroup(99))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        mockMvc.perform(get("/api/groups/99")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void getGroup_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(get("/api/groups/1"))
                .andExpect(status().is4xxClientError());
    }

    // --- GET /api/groups/fetchGroups ---

    @Test
    void fetchGroups_withGroups_returns200AndList() throws Exception {
        GroupEntity group2 = new GroupEntity("Weekend Watch", "xyz98765");
        group2.setCreatedBy(creator);
        when(groupService.getUserGroups("test@example.com")).thenReturn(List.of(group, group2));

        mockMvc.perform(get("/api/groups/fetchGroups")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Movie Night"))
                .andExpect(jsonPath("$[1].name").value("Weekend Watch"));
    }

    @Test
    void fetchGroups_noGroups_returns204NoContent() throws Exception {
        when(groupService.getUserGroups("test@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/api/groups/fetchGroups")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void fetchGroups_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(get("/api/groups/fetchGroups"))
                .andExpect(status().is4xxClientError());
    }

    // --- GET /api/groups/{groupId}/movie/{movieId} ---

    @Test
    void getGroupMovieDetail_returns200WithDTO() throws Exception {
        GroupMovieDetailDTO dto = new GroupMovieDetailDTO(
                "tmdb-1", "Inception",
                List.of("Alice", "Bob"),
                List.of("Charlie"),
                List.of(new GroupMovieDetailDTO.ReviewResponse("Alice", "Great movie!"))
        );
        when(groupService.getMovieDetail(1, "tmdb-1")).thenReturn(dto);

        mockMvc.perform(get("/api/groups/1/movie/tmdb-1")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieId").value("tmdb-1"))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.upvotedByNames.length()").value(2))
                .andExpect(jsonPath("$.upvotedByNames[0]").value("Alice"))
                .andExpect(jsonPath("$.downvotedByNames[0]").value("Charlie"))
                .andExpect(jsonPath("$.reviews[0].authorName").value("Alice"))
                .andExpect(jsonPath("$.reviews[0].content").value("Great movie!"));
    }

    @Test
    void getGroupMovieDetail_movieNotInGroup_returns404() throws Exception {
        when(groupService.getMovieDetail(1, "tmdb-99"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not in group"));

        mockMvc.perform(get("/api/groups/1/movie/tmdb-99")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void getGroupMovieDetail_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(get("/api/groups/1/movie/tmdb-1"))
                .andExpect(status().is4xxClientError());
    }
}
