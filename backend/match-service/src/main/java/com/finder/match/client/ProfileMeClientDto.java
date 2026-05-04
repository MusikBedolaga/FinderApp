package com.finder.match.client;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Фрагмент ответа profile {@code GET /api/profiles/me} для применения фильтров.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProfileMeClientDto {

    private Integer age;
    private String gender;
    private Double latitude;
    private Double longitude;
    private List<String> interests;
    @JsonProperty("filters")
    private SearchFiltersView filters;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SearchFiltersView {
        private Integer minAge;
        private Integer maxAge;
        private Integer maxDistanceKm;
        private String genderPreference;
        private List<String> interests;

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

        public String getGenderPreference() {
            return genderPreference;
        }

        public void setGenderPreference(String genderPreference) {
            this.genderPreference = genderPreference;
        }

        public List<String> getInterests() {
            return interests;
        }

        public void setInterests(List<String> interests) {
            this.interests = interests;
        }
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public List<String> getInterests() {
        return interests;
    }

    public void setInterests(List<String> interests) {
        this.interests = interests;
    }

    public SearchFiltersView getFilters() {
        return filters;
    }

    public void setFilters(SearchFiltersView filters) {
        this.filters = filters;
    }
}
