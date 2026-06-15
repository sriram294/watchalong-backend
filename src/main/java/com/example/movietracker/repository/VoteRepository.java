package com.example.movietracker.repository;

import com.example.movietracker.model.GroupMovieLink;
import com.example.movietracker.model.User;
import com.example.movietracker.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByLinkAndVoter(GroupMovieLink link, User voter);
}
