package com.finder.auth.kafka;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.finder.auth.domain.Gender;

public class UserRegisteredEventPayload {

    @JsonProperty("userId")
    private String userId;
    @JsonProperty("email")
    private String email;
    @JsonProperty("firstName")
    private String firstName;
    @JsonProperty("lastName")
    private String lastName;
    /** Возраст (для bootstrap profile-service). */
    @JsonProperty("age")
    private Integer age;
    @JsonProperty("gender")
    private String gender;
    @JsonProperty("registeredAt")
    private String registeredAt;

    public static UserRegisteredEventPayload of(
            UUID userId,
            String email,
            String firstName,
            String lastName,
            Integer age,
            Gender gender,
            Instant registeredAt) {
        var p = new UserRegisteredEventPayload();
        p.userId = userId.toString();
        p.email = email;
        p.firstName = firstName;
        p.lastName = lastName;
        p.age = age;
        p.gender = gender != null ? gender.name() : null;
        p.registeredAt = registeredAt.toString();
        return p;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(String registeredAt) {
        this.registeredAt = registeredAt;
    }
}
