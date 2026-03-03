package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import com.wheres.api.review.domain.repository.ReviewRepository;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class ReviewFeedSource implements FeedSource {

    private final ReviewRepository reviewRepository;
    private final PlaceRepository placeRepository;
    private final ServiceRepository serviceRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public ReviewFeedSource(ReviewRepository reviewRepository,
                            PlaceRepository placeRepository,
                            ServiceRepository serviceRepository,
                            AliasPhotoResolver aliasPhotoResolver) {
        this.reviewRepository = reviewRepository;
        this.placeRepository = placeRepository;
        this.serviceRepository = serviceRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        if (context.isEmpty()) return List.of();
        return reviewRepository.findByReviewerAliasNames(context.aliasNames(), limit)
                .stream()
                .map(this::toFeedItem)
                .filter(Objects::nonNull)
                .toList();
    }

    private FeedItem toFeedItem(Review review) {
        if (review.getReviewedEntitySlug() == null || review.getReviewedEntityType() == null) return null;

        String reviewerAlias = review.getPerson() != null ? review.getPerson().getAliasName() : null;
        if (reviewerAlias == null) return null;

        String ownerPhotoUrl = aliasPhotoResolver.resolve(reviewerAlias, AliasType.PERSON).orElse(null);
        String reviewedSlug = review.getReviewedEntitySlug();

        String title = null;
        String thumbnailUrl = null;

        if (review.getReviewedEntityType() == ReviewedEntityType.PLACE) {
            Optional<Place> place = placeRepository.findByAliasName(reviewedSlug);
            if (place.isPresent()) {
                title = place.get().getName();
                thumbnailUrl = place.get().getPhotoUrl();
            }
        } else if (review.getReviewedEntityType() == ReviewedEntityType.SERVICE) {
            Optional<Service> service = serviceRepository.findBySlug(reviewedSlug);
            if (service.isPresent()) {
                title = service.get().getTitle();
                List<String> photos = service.get().getPhotoUrls();
                thumbnailUrl = (photos != null && !photos.isEmpty()) ? photos.get(0) : null;
            }
        }

        if (title == null) title = reviewedSlug;

        String commentary = review.getCommentary();

        return FeedItem.builder()
                .slug(reviewedSlug)
                .type(FeedItemType.REVIEW)
                .title(title)
                .subtitle(commentary)
                .thumbnailUrl(thumbnailUrl)
                .ownerAliasName(reviewerAlias)
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(review.getCreatedAt())
                .rating(review.getRating())
                .reviewedEntityType(review.getReviewedEntityType().name())
                .build();
    }
}
