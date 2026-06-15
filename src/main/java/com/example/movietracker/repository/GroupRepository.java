package com.example.movietracker.repository;

import com.example.movietracker.model.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<GroupEntity, Integer> {
    Optional<GroupEntity> findByInviteCode(String inviteCode);
    List<GroupEntity> findByMembersEmail(String email);

}
