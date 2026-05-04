package com.finder.profile.service;

import com.finder.common.exception.DomainException;
import com.finder.profile.domain.ProfileDocument;
import com.finder.profile.domain.ProfileGender;
import com.finder.profile.domain.ProfilePhoto;
import com.finder.profile.domain.SearchFilters;
import com.finder.profile.dto.AddPhotoRequest;
import com.finder.profile.dto.ProfileUpdateRequest;
import com.finder.profile.dto.SearchFiltersRequest;
import com.finder.profile.domain.GenderPreference;
import com.finder.profile.kafka.ProfileUpdatedProducer;
import com.finder.profile.kafka.UserRegisteredEventPayload;
import com.finder.profile.repo.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;
    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private ProfileUpdatedProducer profileUpdatedProducer;

    @InjectMocks
    private ProfileService profileService;

    @Test
    void getByUserId_throwsWhenMissing() {
        when(profileRepository.findByUserId("550e8400-e29b-41d4-a716-446655440000"))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> profileService.getByUserId(UUID.fromString("550e8400-e29b-41d4-a716-446655440000")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "PROFILE_NOT_FOUND");
    }

    @Test
    void applyUserRegistered_createsAndSendsKafka() {
        var uid = "550e8400-e29b-41d4-a716-446655440000";
        when(profileRepository.findByUserId(uid)).thenReturn(Optional.empty());
        when(profileRepository.save(any(ProfileDocument.class))).thenAnswer(i -> {
            var d = i.getArgument(0);
            ((ProfileDocument) d).setId("m1");
            return d;
        });
        var p = new UserRegisteredEventPayload();
        p.setUserId(uid);
        p.setFirstName("A");
        p.setLastName("B");
        p.setAge(30);
        p.setGender("FEMALE");
        profileService.applyUserRegisteredEvent(p);
        var cap = ArgumentCaptor.forClass(ProfileDocument.class);
        verify(profileRepository).save(cap.capture());
        assertThat(cap.getValue().getFirstName()).isEqualTo("A");
        assertThat(cap.getValue().getGender()).isEqualTo(ProfileGender.FEMALE);
        verify(profileUpdatedProducer).send(cap.getValue());
    }

    @Test
    void updateFilters_mergesAndValidates() {
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var doc = ProfileDocument.emptyForUser(uid);
        doc.setId("x1");
        when(profileRepository.findByUserId(uid.toString())).thenReturn(Optional.of(doc));
        when(profileRepository.save(any(ProfileDocument.class))).thenAnswer(i -> i.getArgument(0));
        var req = new SearchFiltersRequest();
        req.setMinAge(20);
        req.setMaxAge(30);
        req.setMaxDistanceKm(10);
        req.setGenderPreference(GenderPreference.ANY);
        req.setInterests(List.of("music"));
        var out = profileService.updateFilters(uid, req);
        assertThat(out.getFilters().getMinAge()).isEqualTo(20);
        verify(profileUpdatedProducer).send(any(ProfileDocument.class));
    }

    @Test
    void updateFilters_rejectsWhenMinAfterMax() {
        var req = new SearchFiltersRequest();
        req.setMinAge(50);
        req.setMaxAge(20);
        req.setMaxDistanceKm(1);
        req.setGenderPreference(GenderPreference.ANY);
        assertThatThrownBy(() -> profileService.updateFilters(UUID.randomUUID(), req))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "VALIDATION");
        verify(profileRepository, never()).save(any());
    }

    @Test
    void addPhoto_appends() {
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var doc = ProfileDocument.emptyForUser(uid);
        doc.setId("d1");
        when(profileRepository.findByUserId(uid.toString()))
                .thenReturn(Optional.of(doc));
        when(profileRepository.save(any(ProfileDocument.class))).thenAnswer(i -> i.getArgument(0));
        var req = new AddPhotoRequest();
        req.setUrl("https://x/u.jpg");
        var r = profileService.addPhoto(uid, req);
        assertThat(r.getPhotos()).hasSize(1);
        assertThat(r.getPhotos().get(0).getUrl()).isEqualTo("https://x/u.jpg");
    }

    @Test
    void removePhoto_removesById() {
        var uid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var doc = ProfileDocument.emptyForUser(uid);
        doc.setId("d1");
        doc.setPhotos(new java.util.ArrayList<>(List.of(ProfilePhoto.of("p1", "https://a"))));
        when(profileRepository.findByUserId(uid.toString()))
                .thenReturn(Optional.of(doc));
        when(profileRepository.save(any(ProfileDocument.class))).thenAnswer(i -> i.getArgument(0));
        profileService.removePhoto(uid, "p1");
        var cap = ArgumentCaptor.forClass(ProfileDocument.class);
        verify(profileRepository).save(cap.capture());
        assertThat(cap.getValue().getPhotos()).isEmpty();
    }
}
