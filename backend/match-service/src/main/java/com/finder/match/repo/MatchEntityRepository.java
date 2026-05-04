package com.finder.match.repo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.finder.match.domain.MatchEntity;
import com.finder.match.domain.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchEntityRepository extends JpaRepository<MatchEntity, UUID> {

    Optional<MatchEntity> findByUserAAndUserB(UUID userA, UUID userB);

    @Query("select m from MatchEntity m where (m.userA = :u or m.userB = :u) and m.status = :s")
    List<MatchEntity> findAllByUserAndStatus(@Param("u") UUID userId, @Param("s") MatchStatus status);

    @Query("select m from MatchEntity m where m.id = :id and (m.userA = :u or m.userB = :u) and m.status = :s")
    Optional<MatchEntity> findByIdForParticipant(
            @Param("id") UUID id, @Param("u") UUID userId, @Param("s") MatchStatus status);
}
