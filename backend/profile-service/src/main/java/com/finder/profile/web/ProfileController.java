package com.finder.profile.web;

import java.util.List;
import java.util.UUID;

import com.finder.common.api.ApiResponse;
import com.finder.profile.dto.AddPhotoRequest;
import com.finder.profile.dto.ProfileResponse;
import com.finder.profile.dto.ProfileUpdateRequest;
import com.finder.profile.dto.SearchFiltersRequest;
import com.finder.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
@Tag(name = "Profiles", description = "Профили (MongoDB), userId из JWT")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    @Operation(summary = "Мой профиль (создаётся пустой при первом обращении; дублирует bootstrap из Kafka user.registered)")
    public ResponseEntity<ApiResponse<ProfileResponse>> me(@AuthenticationPrincipal Jwt jwt) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(profileService.getMine(id)));
    }

    @PutMapping("/me")
    @Operation(summary = "Редактирование моего профиля (интересы и данные; не фото/не фильтры — отдельные пути)")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateMine(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileUpdateRequest request) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(profileService.upsertMine(id, request)));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Публичный просмотр чужого профиля (только с JWT)")
    public ResponseEntity<ApiResponse<ProfileResponse>> byUserId(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getByUserId(userId)));
    }

    @PostMapping("/me/photos")
    @Operation(summary = "Добавить URL фотографии")
    public ResponseEntity<ApiResponse<ProfileResponse>> addPhoto(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddPhotoRequest request) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(profileService.addPhoto(id, request)));
    }

    @DeleteMapping("/me/photos/{photoId}")
    @Operation(summary = "Удалить фото по id")
    public ResponseEntity<Void> removePhoto(
            @AuthenticationPrincipal Jwt jwt, @PathVariable("photoId") String photoId) {
        var id = UUID.fromString(jwt.getSubject());
        profileService.removePhoto(id, photoId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/filters")
    @Operation(summary = "Настроить фильтры поиска (полная замена)")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateFilters(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SearchFiltersRequest request) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(profileService.updateFilters(id, request)));
    }

    @GetMapping("/discover")
    @Operation(summary = "Случайные анкеты (для match-service; excludes — CSV userId)")
    public ResponseEntity<ApiResponse<List<ProfileResponse>>> discover(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "excludes", required = false) String excludes,
            @RequestParam(name = "limit", defaultValue = "20") int limit) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(profileService.discover(id, excludes, limit)));
    }
}
