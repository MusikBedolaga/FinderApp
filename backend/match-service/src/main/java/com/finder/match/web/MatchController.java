package com.finder.match.web;

import java.util.List;
import java.util.UUID;

import com.finder.common.api.ApiResponse;
import com.finder.match.client.ProfileCard;
import com.finder.match.dto.MatchDetailResponse;
import com.finder.match.dto.MatchItemResponse;
import com.finder.match.dto.SwipeRequest;
import com.finder.match.service.MatchBusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
@Tag(name = "Matches", description = "Свайпы, матчи, кандидаты")
public class MatchController {

    private final MatchBusinessService matchBusinessService;

    public MatchController(MatchBusinessService matchBusinessService) {
        this.matchBusinessService = matchBusinessService;
    }

    @GetMapping("/candidates")
    @Operation(summary = "Список анкет с учётом свайпов и фильтра профиля; кэш Redis")
    public ResponseEntity<ApiResponse<List<ProfileCard>>> candidates(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestParam(name = "limit", defaultValue = "20") int limit) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(matchBusinessService.candidates(id, limit, authorization)));
    }

    @PostMapping("/swipes")
    @Operation(summary = "Лайк / дизлайк (однократно на пару)")
    public ResponseEntity<ApiResponse<Void>> swipes(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SwipeRequest request) {
        var id = UUID.fromString(jwt.getSubject());
        matchBusinessService.swipe(id, request);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @GetMapping
    @Operation(summary = "Список моих матчей (ACTIVE)")
    public ResponseEntity<ApiResponse<List<MatchItemResponse>>> myMatches(@AuthenticationPrincipal Jwt jwt) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(matchBusinessService.myMatches(id)));
    }

    @GetMapping("/{matchId}")
    @Operation(summary = "Карточка матча по id")
    public ResponseEntity<ApiResponse<MatchDetailResponse>> getMatch(
            @AuthenticationPrincipal Jwt jwt, @PathVariable("matchId") UUID matchId) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(matchBusinessService.getMatch(id, matchId)));
    }
}
