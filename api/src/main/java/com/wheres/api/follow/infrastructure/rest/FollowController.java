package com.wheres.api.follow.infrastructure.rest;

import com.wheres.api.follow.application.usecase.FollowUseCase;
import com.wheres.api.follow.application.usecase.UnfollowUseCase;
import com.wheres.api.follow.domain.entity.TargetType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/public/follows")
public class FollowController {
    private final FollowUseCase followUseCase;
    private final UnfollowUseCase unfollowUseCase;

    public FollowController(FollowUseCase followUseCase,
                            UnfollowUseCase unfollowUseCase) {
        this.followUseCase = followUseCase;
        this.unfollowUseCase = unfollowUseCase;
    }

    @PostMapping("/{targetType}/{aliasName}")
    public ResponseEntity<Void> follow(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                       @PathVariable String targetType,
                                       @PathVariable String aliasName) {
        followUseCase.execute(userId, TargetType.valueOf(targetType.toUpperCase()), aliasName);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{targetType}/{aliasName}")
    public ResponseEntity<Void> unfollow(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                         @PathVariable String targetType,
                                         @PathVariable String aliasName) {
        unfollowUseCase.execute(userId, TargetType.valueOf(targetType.toUpperCase()), aliasName);
        return ResponseEntity.noContent().build();
    }
}