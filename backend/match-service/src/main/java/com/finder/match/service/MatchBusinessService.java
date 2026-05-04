package com.finder.match.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.finder.common.exception.DomainException;
import com.finder.match.client.ProfileCard;
import com.finder.match.client.ProfileClient;
import com.finder.match.client.ProfileMeClientDto;
import com.finder.match.config.MatchAppProperties;
import com.finder.match.domain.MatchEntity;
import com.finder.match.domain.MatchStatus;
import com.finder.match.domain.SwipeEntity;
import com.finder.match.domain.SwipeType;
import com.finder.match.dto.MatchDetailResponse;
import com.finder.match.dto.MatchItemResponse;
import com.finder.match.dto.SwipeRequest;
import com.finder.match.kafka.MatchEventProducer;
import com.finder.match.repo.MatchEntityRepository;
import com.finder.match.repo.SwipeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchBusinessService {

    private final SwipeRepository swipeRepository;
    private final MatchEntityRepository matchEntityRepository;
    private final MatchEventProducer eventProducer;
    private final ProfileClient profileClient;
    private final CandidateCacheService candidateCache;
    private final MatchAppProperties matchAppProperties;

    public MatchBusinessService(
            SwipeRepository swipeRepository,
            MatchEntityRepository matchEntityRepository,
            MatchEventProducer eventProducer,
            ProfileClient profileClient,
            CandidateCacheService candidateCache,
            MatchAppProperties matchAppProperties) {
        this.swipeRepository = swipeRepository;
        this.matchEntityRepository = matchEntityRepository;
        this.eventProducer = eventProducer;
        this.profileClient = profileClient;
        this.candidateCache = candidateCache;
        this.matchAppProperties = matchAppProperties;
    }

    @Transactional(readOnly = true)
    public List<ProfileCard> candidates(UUID userId, int limit, String authHeader) {
        if (limit <= 0) {
            limit = 20;
        }
        if (limit > 50) {
            limit = 50;
        }
        var cached = candidateCache.get(userId);
        if (cached.isPresent() && !cached.get().isEmpty()) {
            return trim(cached.get(), limit);
        }

        var me = profileClient.getMyProfile(authHeader);
        if (me == null) {
            me = new ProfileMeClientDto();
        }
        var swiped = swipeRepository.findAllToUserIdsByFromUserId(userId);
        var excludes = Stream.concat(Stream.of(userId), swiped.stream())
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        int poolSize =
                Math.min(
                        matchAppProperties.getDiscoverMaxPool(),
                        Math.max(limit * matchAppProperties.getDiscoverOversampleFactor(), limit));
        var raw = profileClient.discover(authHeader, excludes, poolSize);
        var filtered = CandidateFilter.apply(me, raw, limit);
        if (!filtered.isEmpty()) {
            candidateCache.put(userId, filtered);
        }
        return filtered;
    }

    private static List<ProfileCard> trim(List<ProfileCard> list, int limit) {
        if (list.size() <= limit) {
            return list;
        }
        return list.subList(0, limit);
    }

    @Transactional
    public void swipe(UUID userId, SwipeRequest req) {
        if (userId.equals(req.getTargetUserId())) {
            throw new DomainException("INVALID", "Нельзя оценить самого себя");
        }
        if (swipeRepository.existsByFromUserIdAndToUserId(userId, req.getTargetUserId())) {
            throw new DomainException("SWIPE_EXISTS", "Пользователь уже оценён");
        }
        var s = new SwipeEntity();
        s.setFromUserId(userId);
        s.setToUserId(req.getTargetUserId());
        s.setType(req.getType());
        swipeRepository.save(s);
        eventProducer.swipeCreated(s);
        candidateCache.evict(userId);

        if (req.getType() == SwipeType.LIKE) {
            var mutual = swipeRepository.existsByFromUserIdAndToUserIdAndType(
                    req.getTargetUserId(), userId, SwipeType.LIKE);
            if (mutual) {
                var p = MatchEntity.orderedPair(userId, req.getTargetUserId());
                var existing = matchEntityRepository.findByUserAAndUserB(p[0], p[1]);
                if (existing.isEmpty()) {
                    var m = new MatchEntity();
                    m.setUserA(p[0]);
                    m.setUserB(p[1]);
                    m.setStatus(MatchStatus.ACTIVE);
                    var saved = matchEntityRepository.save(m);
                    eventProducer.matchCreated(saved);
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public List<MatchItemResponse> myMatches(UUID userId) {
        return matchEntityRepository.findAllByUserAndStatus(userId, MatchStatus.ACTIVE).stream()
                .map(m -> {
                    var other = m.getUserA().equals(userId) ? m.getUserB() : m.getUserA();
                    return new MatchItemResponse(m.getId(), other, m.getStatus(), m.getCreatedAt());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public MatchDetailResponse getMatch(UUID userId, UUID matchId) {
        var m = matchEntityRepository
                .findByIdForParticipant(matchId, userId, MatchStatus.ACTIVE)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Матч не найден"));
        var r = new MatchDetailResponse();
        r.setMatchId(m.getId());
        r.setUserAId(m.getUserA());
        r.setUserBId(m.getUserB());
        r.setStatus(m.getStatus());
        r.setCreatedAt(m.getCreatedAt());
        r.setOtherUserId(m.getUserA().equals(userId) ? m.getUserB() : m.getUserA());
        return r;
    }
}
