package com.finder.match.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import com.finder.match.client.ProfileCard;
import com.finder.match.client.ProfileMeClientDto;
import org.junit.jupiter.api.Test;

class CandidateFilterTest {

    @Test
    void filtersByAge() {
        var me = new ProfileMeClientDto();
        var f = new ProfileMeClientDto.SearchFiltersView();
        f.setMinAge(25);
        f.setMaxAge(35);
        f.setMaxDistanceKm(100);
        f.setGenderPreference("ANY");
        f.setInterests(List.of());
        me.setFilters(f);
        me.setLatitude(55.0);
        me.setLongitude(37.0);
        var a = card(UUID.randomUUID(), 30, "FEMALE", 55.1, 37.1);
        var b = card(UUID.randomUUID(), 20, "FEMALE", 55.1, 37.1);
        var r = CandidateFilter.apply(me, List.of(a, b), 10);
        assertThat(r).hasSize(1);
        assertThat(r.get(0).getUserId()).isEqualTo(a.getUserId());
    }

    @Test
    void filtersByInterestOverlap() {
        var me = new ProfileMeClientDto();
        var f = new ProfileMeClientDto.SearchFiltersView();
        f.setMinAge(18);
        f.setMaxAge(99);
        f.setMaxDistanceKm(1000);
        f.setGenderPreference("ANY");
        f.setInterests(List.of("music", "hiking"));
        me.setFilters(f);
        var ok = card(UUID.randomUUID(), 20, "MALE", null, null);
        ok.setInterests(List.of("Music", "travel"));
        var bad = card(UUID.randomUUID(), 20, "MALE", null, null);
        bad.setInterests(List.of("sports"));
        var r = CandidateFilter.apply(me, List.of(ok, bad), 10);
        assertThat(r).hasSize(1);
    }

    private static ProfileCard card(UUID id, int age, String gender, Double lat, Double lon) {
        var c = new ProfileCard();
        c.setUserId(id);
        c.setAge(age);
        c.setGender(gender);
        c.setLatitude(lat);
        c.setLongitude(lon);
        c.setInterests(List.of());
        return c;
    }
}
