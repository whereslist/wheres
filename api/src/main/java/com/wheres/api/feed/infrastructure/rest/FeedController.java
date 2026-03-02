package com.wheres.api.feed.infrastructure.rest;

import com.wheres.api.feed.application.dto.FeedItemResponseDTO;
import com.wheres.api.feed.application.usecase.GetFeedUseCase;
import com.wheres.api.feed.infrastructure.presenter.FeedPresenter;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FeedController {

    private final GetFeedUseCase getFeedUseCase;
    private final FeedPresenter feedPresenter;

    public FeedController(GetFeedUseCase getFeedUseCase, FeedPresenter feedPresenter) {
        this.getFeedUseCase = getFeedUseCase;
        this.feedPresenter = feedPresenter;
    }

    @GetMapping("/auth/feed")
    public ResponseEntity<Page<FeedItemResponseDTO>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var feedPage = getFeedUseCase.execute(page, size);
        return ResponseEntity.ok(feedPresenter.toResponsePage(feedPage));
    }
}
