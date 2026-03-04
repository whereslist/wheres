package com.wheres.api.feed.infrastructure.rest;

import com.wheres.api.feed.application.dto.CommunitySectionsResponseDTO;
import com.wheres.api.feed.application.dto.FeedItemResponseDTO;
import com.wheres.api.feed.application.usecase.GetCommunityFeedUseCase;
import com.wheres.api.feed.application.usecase.GetCommunitySectionsFeedUseCase;
import com.wheres.api.feed.application.usecase.GetFeedUseCase;
import com.wheres.api.feed.infrastructure.presenter.FeedPresenter;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class FeedController {

    private final GetFeedUseCase getFeedUseCase;
    private final GetCommunityFeedUseCase getCommunityFeedUseCase;
    private final GetCommunitySectionsFeedUseCase getCommunitySectionsFeedUseCase;
    private final FeedPresenter feedPresenter;

    public FeedController(GetFeedUseCase getFeedUseCase,
                          GetCommunityFeedUseCase getCommunityFeedUseCase,
                          GetCommunitySectionsFeedUseCase getCommunitySectionsFeedUseCase,
                          FeedPresenter feedPresenter) {
        this.getFeedUseCase = getFeedUseCase;
        this.getCommunityFeedUseCase = getCommunityFeedUseCase;
        this.getCommunitySectionsFeedUseCase = getCommunitySectionsFeedUseCase;
        this.feedPresenter = feedPresenter;
    }

    @GetMapping("/auth/feed")
    public ResponseEntity<Page<FeedItemResponseDTO>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var feedPage = getFeedUseCase.execute(page, size);
        return ResponseEntity.ok(feedPresenter.toResponsePage(feedPage));
    }

    @GetMapping("/auth/feed/community")
    public ResponseEntity<Page<FeedItemResponseDTO>> getCommunityFeed(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lon,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) Integer maxAgeDays,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var feedPage = getCommunityFeedUseCase.execute(lat, lon, radiusKm, maxAgeDays, page, size);
        return ResponseEntity.ok(feedPresenter.toResponsePage(feedPage));
    }

    @GetMapping("/auth/feed/community/sections")
    public ResponseEntity<CommunitySectionsResponseDTO> getCommunitySections(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lon,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) Integer maxAgeDays) {
        var result = getCommunitySectionsFeedUseCase.execute(lat, lon, radiusKm, maxAgeDays);
        return ResponseEntity.ok(result);
    }
}
