package com.wheres.api.post.infrastructure.rest;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.application.dto.*;
import com.wheres.api.post.application.usecase.*;
import com.wheres.api.post.domain.repository.ReactionRepository;
import com.wheres.api.post.infrastructure.presenter.PostPresenter;
import com.wheres.api.upload.application.dto.FileInput;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PostController {

    private final CreatePostUseCase createPostUseCase;
    private final GetPostBySlugUseCase getPostBySlugUseCase;
    private final GetPostsByOwnerUseCase getPostsByOwnerUseCase;
    private final GetMyPostsUseCase getMyPostsUseCase;
    private final UpdatePostUseCase updatePostUseCase;
    private final DeletePostUseCase deletePostUseCase;
    private final UploadPostPhotoUseCase uploadPostPhotoUseCase;
    private final IncrementPostViewUseCase incrementPostViewUseCase;
    private final CreateCommentUseCase createCommentUseCase;
    private final GetCommentsByPostUseCase getCommentsByPostUseCase;
    private final DeleteCommentUseCase deleteCommentUseCase;
    private final ToggleReactionUseCase toggleReactionUseCase;
    private final PostPresenter postPresenter;
    private final AccountGateway accountGateway;
    private final ReactionRepository reactionRepository;

    public PostController(
            CreatePostUseCase createPostUseCase,
            GetPostBySlugUseCase getPostBySlugUseCase,
            GetPostsByOwnerUseCase getPostsByOwnerUseCase,
            GetMyPostsUseCase getMyPostsUseCase,
            UpdatePostUseCase updatePostUseCase,
            DeletePostUseCase deletePostUseCase,
            UploadPostPhotoUseCase uploadPostPhotoUseCase,
            IncrementPostViewUseCase incrementPostViewUseCase,
            CreateCommentUseCase createCommentUseCase,
            GetCommentsByPostUseCase getCommentsByPostUseCase,
            DeleteCommentUseCase deleteCommentUseCase,
            ToggleReactionUseCase toggleReactionUseCase,
            PostPresenter postPresenter,
            AccountGateway accountGateway,
            ReactionRepository reactionRepository) {
        this.createPostUseCase = createPostUseCase;
        this.getPostBySlugUseCase = getPostBySlugUseCase;
        this.getPostsByOwnerUseCase = getPostsByOwnerUseCase;
        this.getMyPostsUseCase = getMyPostsUseCase;
        this.updatePostUseCase = updatePostUseCase;
        this.deletePostUseCase = deletePostUseCase;
        this.uploadPostPhotoUseCase = uploadPostPhotoUseCase;
        this.incrementPostViewUseCase = incrementPostViewUseCase;
        this.createCommentUseCase = createCommentUseCase;
        this.getCommentsByPostUseCase = getCommentsByPostUseCase;
        this.deleteCommentUseCase = deleteCommentUseCase;
        this.toggleReactionUseCase = toggleReactionUseCase;
        this.postPresenter = postPresenter;
        this.accountGateway = accountGateway;
        this.reactionRepository = reactionRepository;
    }

    @GetMapping("/public/posts/{slug}")
    public ResponseEntity<PostResponseDTO> getBySlug(@PathVariable String slug) {
        var post = getPostBySlugUseCase.execute(slug);
        return ResponseEntity.ok(postPresenter.toResponseDTO(post, resolveLikedByMe(post.getId())));
    }

    @PostMapping("/public/posts/{slug}/view")
    public ResponseEntity<Void> incrementView(@PathVariable String slug) {
        incrementPostViewUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public/posts")
    public ResponseEntity<Page<PostSummaryDTO>> getPosts(
            @RequestParam(required = false) String ownerAlias,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (ownerAlias != null && !ownerAlias.isBlank()) {
            var posts = getPostsByOwnerUseCase.execute(ownerAlias, page, size);
            return ResponseEntity.ok(postPresenter.toSummaryPage(posts));
        }
        return ResponseEntity.ok(Page.empty());
    }

    @GetMapping("/auth/posts/mine")
    public ResponseEntity<Page<PostSummaryDTO>> getMyPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var posts = getMyPostsUseCase.execute(page, size);
        return ResponseEntity.ok(postPresenter.toSummaryPage(posts));
    }

    @PostMapping("/auth/posts")
    public ResponseEntity<PostResponseDTO> create(@RequestBody @Valid CreatePostRequestDTO dto) {
        var post = createPostUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postPresenter.toResponseDTO(post, false));
    }

    @PutMapping("/auth/posts/{slug}")
    public ResponseEntity<PostResponseDTO> update(
            @PathVariable String slug,
            @RequestBody @Valid UpdatePostRequestDTO dto) {
        var post = updatePostUseCase.execute(slug, dto);
        return ResponseEntity.ok(postPresenter.toResponseDTO(post, false));
    }

    @PostMapping("/auth/posts/{slug}/photos")
    public ResponseEntity<PostResponseDTO> uploadPhoto(
            @PathVariable String slug,
            @RequestParam("file") MultipartFile file) throws IOException {
        FileInput fileInput = new FileInput(file.getInputStream(), file.getOriginalFilename(), file.getContentType());
        var post = uploadPostPhotoUseCase.execute(slug, fileInput);
        return ResponseEntity.ok(postPresenter.toResponseDTO(post, false));
    }

    @DeleteMapping("/auth/posts/{slug}")
    public ResponseEntity<Void> delete(@PathVariable String slug) {
        deletePostUseCase.execute(slug);
        return ResponseEntity.noContent().build();
    }

    // ── Comments ──────────────────────────────────────────────────────────

    @GetMapping("/public/posts/{slug}/comments")
    public ResponseEntity<Page<CommentResponseDTO>> getComments(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var comments = getCommentsByPostUseCase.execute(slug, page, size);
        return ResponseEntity.ok(postPresenter.toCommentPage(comments));
    }

    @PostMapping("/auth/posts/{slug}/comments")
    public ResponseEntity<CommentResponseDTO> createComment(
            @PathVariable String slug,
            @RequestBody @Valid CreateCommentRequestDTO dto) {
        var comment = createCommentUseCase.execute(slug, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postPresenter.toCommentDTO(comment));
    }

    @DeleteMapping("/auth/posts/{slug}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String slug,
            @PathVariable UUID commentId) {
        deleteCommentUseCase.execute(slug, commentId);
        return ResponseEntity.noContent().build();
    }

    // ── Reactions ─────────────────────────────────────────────────────────

    @PostMapping("/auth/posts/{slug}/react")
    public ResponseEntity<Boolean> toggleReaction(@PathVariable String slug) {
        boolean liked = toggleReactionUseCase.execute(slug);
        return ResponseEntity.ok(liked);
    }

    private boolean resolveLikedByMe(UUID postId) {
        return accountGateway.getSessionAccount()
                .map(account -> reactionRepository
                        .findByPostIdAndOwnerAccountId(postId, account.getId())
                        .isPresent())
                .orElse(false);
    }
}
