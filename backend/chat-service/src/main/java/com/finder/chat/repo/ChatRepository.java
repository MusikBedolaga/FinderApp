package com.finder.chat.repo;

import java.util.List;
import java.util.Optional;

import com.finder.chat.domain.ChatDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatRepository extends MongoRepository<ChatDocument, String> {

    Optional<ChatDocument> findByMatchId(String matchId);

    List<ChatDocument> findByParticipantIdsContaining(String userId);
}
