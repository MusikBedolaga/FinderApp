package com.finder.profile.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Критерии поиска в ленте (фильтры).
 */
public class SearchFilters {

    private int minAge = 18;
    private int maxAge = 99;
    private int maxDistanceKm = 100;
    private GenderPreference genderPreference = GenderPreference.ANY;
    private List<String> interests = new ArrayList<>();

    public int getMinAge() {
        return minAge;
    }

    public void setMinAge(int minAge) {
        this.minAge = minAge;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(int maxAge) {
        this.maxAge = maxAge;
    }

    public int getMaxDistanceKm() {
        return maxDistanceKm;
    }

    public void setMaxDistanceKm(int maxDistanceKm) {
        this.maxDistanceKm = maxDistanceKm;
    }

    public GenderPreference getGenderPreference() {
        return genderPreference;
    }

    public void setGenderPreference(GenderPreference genderPreference) {
        this.genderPreference = genderPreference;
    }

    public List<String> getInterests() {
        return interests;
    }

    public void setInterests(List<String> interests) {
        this.interests = interests;
    }

    public static SearchFilters defaults() {
        return new SearchFilters();
    }
}
