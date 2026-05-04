package com.finder.chat.repo;

import java.util.List;
import java.util.Optional;

import com.finder.chat.domain.MessageDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MessageRepository extends MongoRepository<MessageDocument, String> {

    List<MessageDocument> findByChatIdOrderByCreatedAtAsc(String chatId, Pageable p);

    Optional<MessageDocument> findByIdAndChatId(String id, String chatId);
}
