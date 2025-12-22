package com.wheres.api.follow.infrastructure.rest;

import com.wheres.api.follow.application.dto.FollowingDTO;
import com.wheres.api.follow.application.usecase.FollowUseCase;
import com.wheres.api.follow.application.usecase.ListFollowingUseCase;
import com.wheres.api.follow.application.usecase.UnfollowUseCase;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.infrastructure.presenter.FollowPresenter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FollowController {
    private final FollowUseCase followUseCase;
    private final UnfollowUseCase unfollowUseCase;
    private final ListFollowingUseCase listFollowingUseCase;
    private final FollowPresenter followPresenter;

    public FollowController(FollowUseCase followUseCase,
                            UnfollowUseCase unfollowUseCase,
                            ListFollowingUseCase listFollowingUseCase,
                            FollowPresenter followPresenter) {
        this.followUseCase = followUseCase;
        this.unfollowUseCase = unfollowUseCase;
        this.listFollowingUseCase = listFollowingUseCase;
        this.followPresenter = followPresenter;
    }

    @PostMapping("/public/follows/{targetType}/{aliasName}")
    public ResponseEntity<Void> follow(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                       @PathVariable String targetType,
                                       @PathVariable String aliasName) {
        followUseCase.execute(userId, TargetType.valueOf(targetType.toUpperCase()), aliasName);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/public/follows/{targetType}/{aliasName}")
    public ResponseEntity<Void> unfollow(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                         @PathVariable String targetType,
                                         @PathVariable String aliasName) {
        unfollowUseCase.execute(userId, TargetType.valueOf(targetType.toUpperCase()), aliasName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/private/follows/following")
    public ResponseEntity<List<FollowingDTO>> getFollowing(
            @AuthenticationPrincipal(expression = "account.id") UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = listFollowingUseCase.execute(userId, page, size);
        var dto = followPresenter.toDTO(result);
        return ResponseEntity.ok(dto);
    }
}