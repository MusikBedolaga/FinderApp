package com.finder.profile.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.finder.common.exception.DomainException;
import com.finder.profile.domain.GenderPreference;
import com.finder.profile.domain.ProfileDocument;
import com.finder.profile.domain.ProfileGender;
import com.finder.profile.domain.ProfilePhoto;
import com.finder.profile.domain.SearchFilters;
import com.finder.profile.dto.AddPhotoRequest;
import com.finder.profile.dto.PhotoItemResponse;
import com.finder.profile.dto.ProfileResponse;
import com.finder.profile.dto.ProfileUpdateRequest;
import com.finder.profile.dto.SearchFiltersRequest;
import com.finder.profile.dto.SearchFiltersResponse;
import com.finder.profile.kafka.ProfileUpdatedProducer;
import com.finder.profile.kafka.UserRegisteredEventPayload;
import com.finder.profile.repo.ProfileRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final MongoTemplate mongoTemplate;
    private final ProfileUpdatedProducer profileUpdatedProducer;

    public ProfileService(
            ProfileRepository profileRepository,
            MongoTemplate mongoTemplate,
            ProfileUpdatedProducer profileUpdatedProducer) {
        this.profileRepository = profileRepository;
        this.mongoTemplate = mongoTemplate;
        this.profileUpdatedProducer = profileUpdatedProducer;
    }

    @Transactional
    public void applyUserRegisteredEvent(UserRegisteredEventPayload payload) {
        var userId = payload.getUserId();
        if (userId == null) {
            return;
        }
        var opt = findOneByUserId(userId);
        if (opt.isEmpty()) {
            var doc = fromRegistrationEvent(payload);
            var saved = profileRepository.save(doc);
            profileUpdatedProducer.send(saved);
            return;
        }
        var doc = opt.get();
        boolean changed = false;
        if (isBlank(doc.getFirstName()) && notBlank(payload.getFirstName())) {
            doc.setFirstName(payload.getFirstName().trim());
            changed = true;
        }
        if (isBlank(doc.getLastName()) && notBlank(payload.getLastName())) {
            doc.setLastName(payload.getLastName().trim());
            changed = true;
        }
        if (payload.getAge() != null && (doc.getAge() == null || doc.getAge() == 18)) {
            doc.setAge(payload.getAge());
            changed = true;
        }
        if (payload.getGender() != null && doc.getGender() == ProfileGender.PREFER_NOT_TO_SAY) {
            var g = parseGender(payload.getGender());
            if (g != null) {
                doc.setGender(g);
                changed = true;
            }
        }
        if (changed) {
            doc.setUpdatedAt(Instant.now());
            var saved = profileRepository.save(doc);
            profileUpdatedProducer.send(saved);
        }
    }

    @Transactional
    public ProfileResponse upsertMine(UUID userId, ProfileUpdateRequest req) {
        var doc = loadOrCreate(userId);
        if (req.getFirstName() != null) {
            doc.setFirstName(req.getFirstName().trim());
        }
        if (req.getLastName() != null) {
            doc.setLastName(req.getLastName().trim());
        }
        if (req.getAge() != null) {
            doc.setAge(req.getAge());
        }
        if (req.getGender() != null) {
            doc.setGender(req.getGender());
        }
        if (req.getBio() != null) {
            doc.setBio(req.getBio().trim());
        }
        if (req.getCity() != null) {
            doc.setCity(req.getCity().trim());
        }
        if (req.getLatitude() != null) {
            doc.setLatitude(req.getLatitude());
        }
        if (req.getLongitude() != null) {
            doc.setLongitude(req.getLongitude());
        }
        if (req.getInterests() != null) {
            doc.setInterests(new ArrayList<>(req.getInterests()));
        }
        if (req.getNotificationsEnabled() != null) {
            doc.setNotificationsEnabled(req.getNotificationsEnabled());
        }
        touch(doc);
        var saved = profileRepository.save(doc);
        profileUpdatedProducer.send(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getMine(UUID userId) {
        return toResponse(loadOrCreate(userId));
    }

    @Transactional(readOnly = true)
    public ProfileResponse getByUserId(UUID targetUserId) {
        var opt = findOneByUserId(targetUserId.toString());
        if (opt.isEmpty()) {
            throw new DomainException("PROFILE_NOT_FOUND", "Профиль не найден");
        }
        return toResponse(opt.get());
    }

    @Transactional
    public ProfileResponse addPhoto(UUID userId, AddPhotoRequest req) {
        var doc = loadOrCreate(userId);
        var id = UUID.randomUUID().toString();
        var list = new ArrayList<>(doc.getPhotos() == null ? List.of() : doc.getPhotos());
        list.add(ProfilePhoto.of(id, req.getUrl().trim()));
        doc.setPhotos(list);
        touch(doc);
        var saved = profileRepository.save(doc);
        profileUpdatedProducer.send(saved);
        return toResponse(saved);
    }

    @Transactional
    public void removePhoto(UUID userId, String photoId) {
        var doc = loadOrCreate(userId);
        if (doc.getPhotos() == null) {
            throw new DomainException("PHOTO_NOT_FOUND", "Фото не найдено");
        }
        var next = doc.getPhotos().stream()
                .filter(p -> !p.getId().equals(photoId))
                .collect(Collectors.toCollection(ArrayList::new));
        if (next.size() == doc.getPhotos().size()) {
            throw new DomainException("PHOTO_NOT_FOUND", "Фото не найдено");
        }
        doc.setPhotos(next);
        touch(doc);
        var saved = profileRepository.save(doc);
        profileUpdatedProducer.send(saved);
    }

    @Transactional
    public ProfileResponse updateFilters(UUID userId, SearchFiltersRequest req) {
        if (req.getMinAge() > req.getMaxAge()) {
            throw new DomainException("VALIDATION", "minAge не может быть больше maxAge");
        }
        var doc = loadOrCreate(userId);
        var f = doc.getFilters() != null ? doc.getFilters() : SearchFilters.defaults();
        f.setMinAge(req.getMinAge());
        f.setMaxAge(req.getMaxAge());
        f.setMaxDistanceKm(req.getMaxDistanceKm());
        f.setGenderPreference(req.getGenderPreference());
        f.setInterests(req.getInterests() == null ? new ArrayList<>() : new ArrayList<>(req.getInterests()));
        doc.setFilters(f);
        touch(doc);
        var saved = profileRepository.save(doc);
        profileUpdatedProducer.send(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> discover(UUID viewerId, String excludeCsv, int limit) {
        var ex = new ArrayList<UUID>();
        ex.add(viewerId);
        if (excludeCsv != null && !excludeCsv.isBlank()) {
            for (String p : excludeCsv.split(",")) {
                var t = p.trim();
                if (!t.isEmpty()) {
                    try {
                        ex.add(UUID.fromString(t));
                    } catch (IllegalArgumentException ignored) {
                        // skip
                    }
                }
            }
        }
        var exStrings = ex.stream().map(UUID::toString).toList();
        if (limit <= 0) {
            limit = 20;
        }
        if (limit > 50) {
            limit = 50;
        }
        Criteria c = Criteria.where("userId").nin(exStrings);
        Aggregation agg = Aggregation.newAggregation(Aggregation.match(c), Aggregation.sample(limit));
        AggregationResults<ProfileDocument> r = mongoTemplate.aggregate(agg, "profiles", ProfileDocument.class);
        return r.getMappedResults().stream().map(this::toResponse).toList();
    }

    private ProfileDocument loadOrCreate(UUID userId) {
        return findOneByUserId(userId.toString())
                .orElseGet(() -> profileRepository.save(ProfileDocument.emptyForUser(userId)));
    }

    private java.util.Optional<ProfileDocument> findOneByUserId(String userId) {
        try {
            return profileRepository.findByUserId(userId);
        } catch (IncorrectResultSizeDataAccessException ignored) {
            return dedupeByUserId(userId);
        }
    }

    private java.util.Optional<ProfileDocument> dedupeByUserId(String userId) {
        var docs = profileRepository.findAllByUserId(userId);
        if (docs.isEmpty()) {
            return java.util.Optional.empty();
        }
        if (docs.size() == 1) {
            return java.util.Optional.of(docs.get(0));
        }
        var best = docs.stream()
                .max(java.util.Comparator
                        .comparingInt(ProfileService::profileCompletenessScore)
                        .thenComparing(
                                ProfileDocument::getUpdatedAt,
                                java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder())
                        )
                        .thenComparing(
                                ProfileDocument::getCreatedAt,
                                java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder())
                        ))
                .orElse(docs.get(0));
        docs.stream()
                .filter(doc -> !java.util.Objects.equals(doc.getId(), best.getId()))
                .forEach(profileRepository::delete);
        return java.util.Optional.of(best);
    }

    private static int profileCompletenessScore(ProfileDocument doc) {
        int score = 0;
        if (notBlank(doc.getFirstName())) {
            score += 4;
        }
        if (notBlank(doc.getLastName())) {
            score += 4;
        }
        if (doc.getAge() != null && doc.getAge() > 18) {
            score += 2;
        }
        if (doc.getGender() != null && doc.getGender() != ProfileGender.PREFER_NOT_TO_SAY) {
            score += 2;
        }
        if (notBlank(doc.getBio())) {
            score += 1;
        }
        if (notBlank(doc.getCity())) {
            score += 1;
        }
        if (doc.getInterests() != null && !doc.getInterests().isEmpty()) {
            score += 1;
        }
        if (doc.getPhotos() != null && !doc.getPhotos().isEmpty()) {
            score += 1;
        }
        return score;
    }

    private static void touch(ProfileDocument doc) {
        doc.setUpdatedAt(Instant.now());
        if (doc.getCreatedAt() == null) {
            doc.setCreatedAt(doc.getUpdatedAt());
        }
    }

    private static ProfileDocument fromRegistrationEvent(UserRegisteredEventPayload e) {
        var p = ProfileDocument.emptyForUser(UUID.fromString(e.getUserId()));
        p.setFirstName(nvl(e.getFirstName(), ""));
        p.setLastName(nvl(e.getLastName(), ""));
        if (e.getAge() != null) {
            p.setAge(e.getAge());
        }
        if (e.getGender() != null) {
            var g = parseGender(e.getGender());
            if (g != null) {
                p.setGender(g);
            }
        }
        p.setCreatedAt(Instant.now());
        p.setUpdatedAt(p.getCreatedAt());
        return p;
    }

    private static String nvl(String a, String b) {
        return a == null ? b : a.trim();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static ProfileGender parseGender(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return ProfileGender.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private ProfileResponse toResponse(ProfileDocument d) {
        var r = new ProfileResponse();
        r.setId(d.getId());
        r.setUserId(UUID.fromString(d.getUserId()));
        r.setFirstName(d.getFirstName());
        r.setLastName(d.getLastName());
        r.setDisplayName(buildDisplayName(d.getFirstName(), d.getLastName()));
        r.setAge(d.getAge());
        r.setGender(d.getGender());
        r.setBio(d.getBio());
        r.setCity(d.getCity());
        r.setLatitude(d.getLatitude());
        r.setLongitude(d.getLongitude());
        r.setInterests(d.getInterests() == null ? List.of() : d.getInterests());
        if (d.getPhotos() == null) {
            r.setPhotos(List.of());
        } else {
            r.setPhotos(d.getPhotos().stream()
                    .map(ph -> new PhotoItemResponse(ph.getId(), ph.getUrl()))
                    .toList());
        }
        r.setFilters(mapFilters(d.getFilters()));
        r.setNotificationsEnabled(d.isNotificationsEnabled());
        r.setCreatedAt(d.getCreatedAt());
        r.setUpdatedAt(d.getUpdatedAt());
        return r;
    }

    private static SearchFiltersResponse mapFilters(SearchFilters f) {
        var s = f != null ? f : SearchFilters.defaults();
        var r = new SearchFiltersResponse();
        r.setMinAge(s.getMinAge());
        r.setMaxAge(s.getMaxAge());
        r.setMaxDistanceKm(s.getMaxDistanceKm());
        r.setGenderPreference(s.getGenderPreference() != null ? s.getGenderPreference() : GenderPreference.ANY);
        r.setInterests(s.getInterests() == null ? List.of() : s.getInterests());
        return r;
    }

    private static String buildDisplayName(String first, String last) {
        if (!StringUtils.hasText(first) && !StringUtils.hasText(last)) {
            return "Пользователь";
        }
        return ((first != null ? first : "") + " " + (last != null ? last : "")).trim();
    }
}
