package com.wheres.api.feed.infrastructure.rest;

import com.wheres.api.feed.application.dto.DiscoveryFeedResponseDTO;
import com.wheres.api.feed.application.dto.NeighborhoodSectionsResponseDTO;
import com.wheres.api.feed.application.dto.FeedItemResponseDTO;
import com.wheres.api.feed.application.usecase.GetCommunityFeedUseCase;
import com.wheres.api.feed.application.usecase.GetDiscoveryFeedUseCase;
import com.wheres.api.feed.application.usecase.GetNeighborhoodFeedUseCase;
import com.wheres.api.feed.application.usecase.GetNeighborhoodSectionsFeedUseCase;
import com.wheres.api.feed.application.usecase.GetFeedUseCase;
import com.wheres.api.feed.infrastructure.presenter.FeedPresenter;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class FeedController {

    private final GetFeedUseCase getFeedUseCase;
    private final GetNeighborhoodFeedUseCase getNeighborhoodFeedUseCase;
    private final GetNeighborhoodSectionsFeedUseCase getNeighborhoodSectionsFeedUseCase;
    private final GetDiscoveryFeedUseCase getDiscoveryFeedUseCase;
    private final GetCommunityFeedUseCase getCommunityFeedUseCase;
    private final FeedPresenter feedPresenter;

    public FeedController(GetFeedUseCase getFeedUseCase,
                          GetNeighborhoodFeedUseCase getNeighborhoodFeedUseCase,
                          GetNeighborhoodSectionsFeedUseCase getNeighborhoodSectionsFeedUseCase,
                          GetDiscoveryFeedUseCase getDiscoveryFeedUseCase,
                          GetCommunityFeedUseCase getCommunityFeedUseCase,
                          FeedPresenter feedPresenter) {
        this.getFeedUseCase = getFeedUseCase;
        this.getNeighborhoodFeedUseCase = getNeighborhoodFeedUseCase;
        this.getNeighborhoodSectionsFeedUseCase = getNeighborhoodSectionsFeedUseCase;
        this.getDiscoveryFeedUseCase = getDiscoveryFeedUseCase;
        this.getCommunityFeedUseCase = getCommunityFeedUseCase;
        this.feedPresenter = feedPresenter;
    }

    @GetMapping("/auth/feed")
    public ResponseEntity<Page<FeedItemResponseDTO>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var feedPage = getFeedUseCase.execute(page, size);
        return ResponseEntity.ok(feedPresenter.toResponsePage(feedPage));
    }

    @GetMapping("/auth/feed/neighborhood")
    public ResponseEntity<Page<FeedItemResponseDTO>> getNeighborhoodFeed(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lon,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) Integer maxAgeDays,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var feedPage = getNeighborhoodFeedUseCase.execute(lat, lon, radiusKm, maxAgeDays, page, size);
        return ResponseEntity.ok(feedPresenter.toResponsePage(feedPage));
    }

    @GetMapping("/auth/feed/neighborhood/sections")
    public ResponseEntity<NeighborhoodSectionsResponseDTO> getNeighborhoodSections(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lon,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) Integer maxAgeDays) {
        var result = getNeighborhoodSectionsFeedUseCase.execute(lat, lon, radiusKm, maxAgeDays);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/auth/feed/discover")
    public ResponseEntity<DiscoveryFeedResponseDTO> getDiscoveryFeed(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lon,
            @RequestParam(required = false) Double radiusKm) {
        var result = getDiscoveryFeedUseCase.execute(lat, lon, radiusKm);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/public/communities/{aliasName}/feed")
    public ResponseEntity<Page<FeedItemResponseDTO>> getCommunityFeed(
            @PathVariable String aliasName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var feedPage = getCommunityFeedUseCase.execute(aliasName, page, size);
        return ResponseEntity.ok(feedPresenter.toResponsePage(feedPage));
    }
}
