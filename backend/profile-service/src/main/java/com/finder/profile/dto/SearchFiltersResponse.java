package com.finder.profile.dto;

import java.util.List;

import com.finder.profile.domain.GenderPreference;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SearchFilters")
public class SearchFiltersResponse {

    private int minAge;
    private int maxAge;
    private int maxDistanceKm;
    private GenderPreference genderPreference;
    private List<String> interests;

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
}
