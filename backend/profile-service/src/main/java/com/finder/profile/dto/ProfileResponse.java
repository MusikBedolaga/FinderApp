package com.finder.profile.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.finder.profile.domain.ProfileGender;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Профиль; {@code displayName} — краткое отображаемое имя (для ленты / совместимости).
 */
@Schema(name = "Profile")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfileResponse {

    @Schema(description = "Mongo _id")
    private String id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String displayName;
    private Integer age;
    private ProfileGender gender;
    private String bio;
    private String city;
    private Double latitude;
    private Double longitude;
    private List<String> interests;
    private List<PhotoItemResponse> photos;
    private SearchFiltersResponse filters;
    private boolean notificationsEnabled;
    private Instant createdAt;
    private Instant updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public ProfileGender getGender() {
        return gender;
    }

    public void setGender(ProfileGender gender) {
        this.gender = gender;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public List<PhotoItemResponse> getPhotos() {
        return photos;
    }

    public void setPhotos(List<PhotoItemResponse> photos) {
        this.photos = photos;
    }

    public SearchFiltersResponse getFilters() {
        return filters;
    }

    public void setFilters(SearchFiltersResponse filters) {
        this.filters = filters;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
