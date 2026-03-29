package com.wheres.api.communitypost.infrastructure.rest;

import com.wheres.api.communitypost.application.dto.CommunityCommentResponseDTO;
import com.wheres.api.communitypost.application.dto.CommunityPostResponseDTO;
import com.wheres.api.communitypost.application.dto.CreateCommunityCommentRequestDTO;
import com.wheres.api.communitypost.application.dto.CreateCommunityPostRequestDTO;
import com.wheres.api.communitypost.application.usecase.*;
import com.wheres.api.communitypost.infrastructure.presenter.CommunityPostPresenter;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CommunityPostController {

    private final CreateCommunityPostUseCase createCommunityPostUseCase;
    private final ListCommunityPostsUseCase listCommunityPostsUseCase;
    private final ToggleCommunityReactionUseCase toggleCommunityReactionUseCase;
    private final TogglePinCommunityPostUseCase togglePinCommunityPostUseCase;
    private final CreateCommunityCommentUseCase createCommunityCommentUseCase;
    private final ListCommunityCommentsUseCase listCommunityCommentsUseCase;
    private final DeleteCommunityCommentUseCase deleteCommunityCommentUseCase;
    private final CommunityPostPresenter communityPostPresenter;

    public CommunityPostController(
            CreateCommunityPostUseCase createCommunityPostUseCase,
            ListCommunityPostsUseCase listCommunityPostsUseCase,
            ToggleCommunityReactionUseCase toggleCommunityReactionUseCase,
            TogglePinCommunityPostUseCase togglePinCommunityPostUseCase,
            CreateCommunityCommentUseCase createCommunityCommentUseCase,
            ListCommunityCommentsUseCase listCommunityCommentsUseCase,
            DeleteCommunityCommentUseCase deleteCommunityCommentUseCase,
            CommunityPostPresenter communityPostPresenter) {
        this.createCommunityPostUseCase = createCommunityPostUseCase;
        this.listCommunityPostsUseCase = listCommunityPostsUseCase;
        this.toggleCommunityReactionUseCase = toggleCommunityReactionUseCase;
        this.togglePinCommunityPostUseCase = togglePinCommunityPostUseCase;
        this.createCommunityCommentUseCase = createCommunityCommentUseCase;
        this.listCommunityCommentsUseCase = listCommunityCommentsUseCase;
        this.deleteCommunityCommentUseCase = deleteCommunityCommentUseCase;
        this.communityPostPresenter = communityPostPresenter;
    }

    @GetMapping("/public/communities/{aliasName}/posts")
    public ResponseEntity<Page<CommunityPostResponseDTO>> getPosts(
            @PathVariable String aliasName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var posts = listCommunityPostsUseCase.execute(aliasName, page, size);
        return ResponseEntity.ok(communityPostPresenter.toPage(posts));
    }

    @PostMapping("/communities/{aliasName}/posts")
    public ResponseEntity<CommunityPostResponseDTO> create(
            @PathVariable String aliasName,
            @Valid @RequestBody CreateCommunityPostRequestDTO dto) {
        var post = createCommunityPostUseCase.execute(aliasName, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(communityPostPresenter.toResponseDTO(post));
    }

    @PostMapping("/communities/posts/{postSlug}/react")
    public ResponseEntity<Map<String, Boolean>> toggleReaction(@PathVariable String postSlug) {
        boolean liked = toggleCommunityReactionUseCase.execute(postSlug);
        return ResponseEntity.ok(Map.of("liked", liked));
    }

    @PostMapping("/communities/posts/{postSlug}/pin")
    public ResponseEntity<Map<String, Boolean>> togglePin(@PathVariable String postSlug) {
        boolean pinned = togglePinCommunityPostUseCase.execute(postSlug);
        return ResponseEntity.ok(Map.of("pinned", pinned));
    }

    @GetMapping("/public/communities/posts/{postSlug}/comments")
    public ResponseEntity<Page<CommunityCommentResponseDTO>> getComments(
            @PathVariable String postSlug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var comments = listCommunityCommentsUseCase.execute(postSlug, page, size);
        return ResponseEntity.ok(communityPostPresenter.toCommentPage(comments));
    }

    @PostMapping("/communities/posts/{postSlug}/comments")
    public ResponseEntity<CommunityCommentResponseDTO> createComment(
            @PathVariable String postSlug,
            @Valid @RequestBody CreateCommunityCommentRequestDTO dto) {
        var comment = createCommunityCommentUseCase.execute(postSlug, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(communityPostPresenter.toCommentDTO(comment));
    }

    @DeleteMapping("/communities/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable UUID commentId) {
        deleteCommunityCommentUseCase.execute(commentId);
        return ResponseEntity.ok().build();
    }
}
