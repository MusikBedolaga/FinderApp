package com.finder.match.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.finder.common.exception.DomainException;
import com.finder.match.client.ProfileClient;
import com.finder.match.client.ProfileMeClientDto;
import com.finder.match.config.MatchAppProperties;
import com.finder.match.domain.MatchEntity;
import com.finder.match.domain.SwipeType;
import com.finder.match.dto.SwipeRequest;
import com.finder.match.kafka.MatchEventProducer;
import com.finder.match.repo.MatchEntityRepository;
import com.finder.match.repo.SwipeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MatchBusinessServiceTest {

    @Mock
    private SwipeRepository swipeRepository;
    @Mock
    private MatchEntityRepository matchEntityRepository;
    @Mock
    private MatchEventProducer eventProducer;
    @Mock
    private ProfileClient profileClient;
    @Mock
    private CandidateCacheService candidateCache;
    @Mock
    private MatchAppProperties appProperties;

    private MatchBusinessService newService() {
        return new MatchBusinessService(
                swipeRepository,
                matchEntityRepository,
                eventProducer,
                profileClient,
                candidateCache,
                appProperties
        );
    }

    @Test
    void swipe_rejectsDuplicate() {
        var service = newService();
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var to = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
        when(swipeRepository.existsByFromUserIdAndToUserId(uid, to)).thenReturn(true);
        var req = new SwipeRequest();
        req.setTargetUserId(to);
        req.setType(SwipeType.LIKE);
        assertThatThrownBy(() -> service.swipe(uid, req))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "SWIPE_EXISTS");
        verify(eventProducer, never()).swipeCreated(any());
    }

    @Test
    void swipe_createsMatchOnMutualLike() {
        var service = newService();
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var to = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
        var req = new SwipeRequest();
        req.setTargetUserId(to);
        req.setType(SwipeType.LIKE);
        when(swipeRepository.existsByFromUserIdAndToUserId(uid, to)).thenReturn(false);
        when(swipeRepository.existsByFromUserIdAndToUserIdAndType(to, uid, SwipeType.LIKE)).thenReturn(true);
        when(matchEntityRepository.findByUserAAndUserB(any(), any())).thenReturn(Optional.empty());
        when(matchEntityRepository.save(any(MatchEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.swipe(uid, req);

        var matchCaptor = ArgumentCaptor.forClass(MatchEntity.class);
        verify(matchEntityRepository).save(matchCaptor.capture());
        verify(eventProducer).matchCreated(matchCaptor.getValue());
        verify(candidateCache).evict(uid);
    }

    @Test
    void candidates_usesCacheWhenPresent() {
        var service = newService();
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var cached = new com.finder.match.client.ProfileCard();
        cached.setUserId(UUID.randomUUID());
        when(candidateCache.get(uid)).thenReturn(Optional.of(List.of(cached)));
        var l = service.candidates(uid, 20, "Bearer x");
        org.assertj.core.api.Assertions.assertThat(l).hasSize(1);
        verify(profileClient, never()).discover(anyString(), anyString(), anyInt());
    }

    @Test
    void candidates_fetchesFromProfileWhenNoCache() {
        var service = newService();
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        when(candidateCache.get(uid)).thenReturn(Optional.empty());
        when(profileClient.getMyProfile("Bearer t")).thenReturn(new ProfileMeClientDto());
        when(swipeRepository.findAllToUserIdsByFromUserId(uid)).thenReturn(List.of());
        when(appProperties.getDiscoverOversampleFactor()).thenReturn(4);
        when(appProperties.getDiscoverMaxPool()).thenReturn(80);
        when(profileClient.discover(anyString(), anyString(), anyInt()))
                .thenReturn(List.of());
        var l = service.candidates(uid, 20, "Bearer t");
        org.assertj.core.api.Assertions.assertThat(l).isEmpty();
    }
}
