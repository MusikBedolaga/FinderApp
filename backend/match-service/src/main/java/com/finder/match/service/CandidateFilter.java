package com.finder.match.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import com.finder.match.client.ProfileCard;
import com.finder.match.client.ProfileMeClientDto;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * Пост-фильтрация кандидатов по данным и фильтру из {@code GET /api/profiles/me}.
 */
public final class CandidateFilter {

    private CandidateFilter() {}

    public static List<ProfileCard> apply(ProfileMeClientDto me, List<ProfileCard> pool, int limit) {
        if (pool == null || pool.isEmpty() || limit <= 0) {
            return List.of();
        }
        var f = me != null && me.getFilters() != null ? me.getFilters() : new ProfileMeClientDto.SearchFiltersView();
        int minAge = f.getMinAge() != null ? f.getMinAge() : 18;
        int maxAge = f.getMaxAge() != null ? f.getMaxAge() : 99;
        int maxKm = f.getMaxDistanceKm() != null ? f.getMaxDistanceKm() : 100;
        var pref = f.getGenderPreference() != null ? f.getGenderPreference().trim().toUpperCase(Locale.ROOT) : "ANY";
        var filterInterests = f.getInterests() == null ? List.<String>of() : f.getInterests();
        var viewerLat = me != null ? me.getLatitude() : null;
        var viewerLon = me != null ? me.getLongitude() : null;

        var out = new ArrayList<ProfileCard>();
        for (var c : pool) {
            if (c.getAge() == null || c.getAge() < minAge || c.getAge() > maxAge) {
                continue;
            }
            if (!matchesGender(pref, c.getGender())) {
                continue;
            }
            if (!interestOverlapOk(filterInterests, c.getInterests())) {
                continue;
            }
            if (viewerLat != null
                    && viewerLon != null
                    && c.getLatitude() != null
                    && c.getLongitude() != null) {
                var d = GeoUtils.distanceKm(viewerLat, viewerLon, c.getLatitude(), c.getLongitude());
                if (d >= 0 && d > maxKm) {
                    continue;
                }
            }
            out.add(c);
            if (out.size() >= limit) {
                break;
            }
        }
        return out;
    }

    private static boolean matchesGender(String genderPreference, String candidateGender) {
        if (genderPreference == null || "ANY".equals(genderPreference)) {
            return true;
        }
        if (!StringUtils.hasText(candidateGender)) {
            return "PREFER_NOT_TO_SAY".equals(genderPreference) || "OTHER".equals(genderPreference);
        }
        var g = candidateGender.trim().toUpperCase(Locale.ROOT);
        if ("MALE".equals(genderPreference)) {
            return "MALE".equals(g);
        }
        if ("FEMALE".equals(genderPreference)) {
            return "FEMALE".equals(g);
        }
        if ("OTHER".equals(genderPreference)) {
            return "OTHER".equals(g) || "PREFER_NOT_TO_SAY".equals(g);
        }
        return true;
    }

    private static boolean interestOverlapOk(List<String> filterInterests, List<String> cardInterests) {
        if (CollectionUtils.isEmpty(filterInterests)) {
            return true;
        }
        if (cardInterests == null) {
            return false;
        }
        var wanted = new HashSet<String>();
        for (String s : filterInterests) {
            if (s != null && !s.isBlank()) {
                wanted.add(s.trim().toLowerCase(Locale.ROOT));
            }
        }
        if (wanted.isEmpty()) {
            return true;
        }
        var have = new HashSet<String>();
        for (String s : cardInterests) {
            if (s != null && !s.isBlank()) {
                have.add(s.trim().toLowerCase(Locale.ROOT));
            }
        }
        for (String w : wanted) {
            if (have.contains(w)) {
                return true;
            }
        }
        return false;
    }
}
