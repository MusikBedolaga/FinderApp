package com.finder.profile.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("profiles")
public class ProfileDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;

    private String firstName;
    private String lastName;
    private Integer age;
    private ProfileGender gender;
    private String bio;
    private String city;
    private Double latitude;
    private Double longitude;
    private List<String> interests = new ArrayList<>();
    private List<ProfilePhoto> photos = new ArrayList<>();
    private SearchFilters filters = SearchFilters.defaults();
    private boolean notificationsEnabled = true;
    private Instant createdAt;
    private Instant updatedAt;

    public static ProfileDocument emptyForUser(UUID userId) {
        var p = new ProfileDocument();
        p.setUserId(userId.toString());
        p.setFirstName("");
        p.setLastName("");
        p.setInterests(new ArrayList<>());
        p.setPhotos(new ArrayList<>());
        p.setFilters(SearchFilters.defaults());
        var now = Instant.now();
        p.setCreatedAt(now);
        p.setUpdatedAt(now);
        p.setAge(18);
        p.setGender(ProfileGender.PREFER_NOT_TO_SAY);
        p.setBio("");
        return p;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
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

    public List<ProfilePhoto> getPhotos() {
        return photos;
    }

    public void setPhotos(List<ProfilePhoto> photos) {
        this.photos = photos;
    }

    public SearchFilters getFilters() {
        return filters;
    }

    public void setFilters(SearchFilters filters) {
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
