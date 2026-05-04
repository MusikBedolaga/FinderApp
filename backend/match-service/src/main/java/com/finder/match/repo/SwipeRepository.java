package com.finder.match.repo;

import java.util.List;
import java.util.UUID;

import com.finder.match.domain.SwipeEntity;
import com.finder.match.domain.SwipeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SwipeRepository extends JpaRepository<SwipeEntity, UUID> {

    @Query("select s from SwipeEntity s where s.fromUserId = :u")
    List<SwipeEntity> findAllByFromUserId(@Param("u") UUID userId);

    @Query("select s.toUserId from SwipeEntity s where s.fromUserId = :u")
    List<UUID> findAllToUserIdsByFromUserId(@Param("u") UUID userId);

    boolean existsByFromUserIdAndToUserId(UUID fromUserId, UUID toUserId);

    boolean existsByFromUserIdAndToUserIdAndType(UUID fromUserId, UUID toUserId, SwipeType type);
}
