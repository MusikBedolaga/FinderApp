package com.finder.admin.dto;

import java.time.Instant;
import java.util.UUID;

import com.finder.admin.user.AccountStatus;
import com.finder.admin.user.GenderName;
import com.finder.admin.user.UserRoleName;

public class AdminUserView {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private Integer age;
    private GenderName gender;
    private UserRoleName role;
    private AccountStatus status;
    private boolean emailVerified;
    private Instant createdAt;
    private Instant updatedAt;

    public AdminUserView() {
    }

    public AdminUserView(
            UUID id,
            String email,
            String firstName,
            String lastName,
            Integer age,
            GenderName gender,
            UserRoleName role,
            AccountStatus status,
            boolean emailVerified,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.role = role;
        this.status = status;
        this.emailVerified = emailVerified;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public GenderName getGender() {
        return gender;
    }

    public void setGender(GenderName gender) {
        this.gender = gender;
    }

    public UserRoleName getRole() {
        return role;
    }

    public void setRole(UserRoleName role) {
        this.role = role;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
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
