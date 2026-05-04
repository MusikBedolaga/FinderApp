package com.finder.profile.dto;

import java.util.List;

import com.finder.profile.domain.GenderPreference;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "SearchFiltersUpdate", description = "PUT /me/filters: целиком заменяет критерии поиска")
public class SearchFiltersRequest {

    @NotNull
    @Min(18)
    @Max(120)
    private Integer minAge;

    @NotNull
    @Min(18)
    @Max(120)
    private Integer maxAge;

    @NotNull
    @Min(1)
    @Max(20000)
    private Integer maxDistanceKm;

    @NotNull
    private GenderPreference genderPreference;

    private List<@Size(max = 64) String> interests;

    public Integer getMinAge() {
        return minAge;
    }

    public void setMinAge(Integer minAge) {
        this.minAge = minAge;
    }

    public Integer getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(Integer maxAge) {
        this.maxAge = maxAge;
    }

    public Integer getMaxDistanceKm() {
        return maxDistanceKm;
    }

    public void setMaxDistanceKm(Integer maxDistanceKm) {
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
