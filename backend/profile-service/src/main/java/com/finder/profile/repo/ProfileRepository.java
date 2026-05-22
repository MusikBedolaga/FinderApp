package com.finder.profile.repo;

import java.util.List;
import java.util.Optional;

import com.finder.profile.domain.ProfileDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProfileRepository extends MongoRepository<ProfileDocument, String> {

    Optional<ProfileDocument> findByUserId(String userId);

    List<ProfileDocument> findAllByUserId(String userId);

    long countByUserIdNotIn(List<String> userIds);
}
