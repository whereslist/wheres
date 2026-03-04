package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import com.wheres.api.review.domain.repository.ReviewRepository;
import com.wheres.api.service.domain.repository.ServiceRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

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
        List<Review> reviews = reviewRepository.findByReviewerAliasNames(context.aliasNames(), limit);

        // 1. Collect all reviewer alias names for batch photo resolve
        Map<String, AliasType> photoKeys = new HashMap<>();
        Set<String> placeSlugs = new HashSet<>();
        Set<String> serviceSlugs = new HashSet<>();

        for (Review review : reviews) {
            String reviewerAlias = review.getPerson() != null ? review.getPerson().getAliasName() : null;
            if (reviewerAlias != null) {
                photoKeys.put(reviewerAlias, AliasType.PERSON);
            }
            if (review.getReviewedEntitySlug() != null && review.getReviewedEntityType() != null) {
                if (review.getReviewedEntityType() == ReviewedEntityType.PLACE) {
                    placeSlugs.add(review.getReviewedEntitySlug());
                } else if (review.getReviewedEntityType() == ReviewedEntityType.SERVICE) {
                    serviceSlugs.add(review.getReviewedEntitySlug());
                }
            }
        }

        // 2. Batch fetch: reviewer photos (1 query), place name+photo (1 query), service title+photo (1 query)
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);
        Map<String, String[]> placeData = placeRepository.findNameAndPhotoByAliasNameIn(placeSlugs);
        Map<String, String[]> serviceData = serviceRepository.findTitleAndPhotoBySlugIn(serviceSlugs);

        // 3. Map to FeedItems using pre-fetched data
        return reviews.stream()
                .map(r -> toFeedItem(r, photos, placeData, serviceData))
                .filter(Objects::nonNull)
                .toList();
    }

    private FeedItem toFeedItem(Review review,
                                Map<String, String> photos,
                                Map<String, String[]> placeData,
                                Map<String, String[]> serviceData) {
        if (review.getReviewedEntitySlug() == null || review.getReviewedEntityType() == null) return null;

        String reviewerAlias = review.getPerson() != null ? review.getPerson().getAliasName() : null;
        if (reviewerAlias == null) return null;

        String ownerPhotoUrl = photos.get(reviewerAlias);
        String reviewedSlug = review.getReviewedEntitySlug();

        String title = null;
        String thumbnailUrl = null;

        if (review.getReviewedEntityType() == ReviewedEntityType.PLACE) {
            String[] data = placeData.get(reviewedSlug);
            if (data != null) {
                title = data[0];
                thumbnailUrl = data[1];
            }
        } else if (review.getReviewedEntityType() == ReviewedEntityType.SERVICE) {
            String[] data = serviceData.get(reviewedSlug);
            if (data != null) {
                title = data[0];
                thumbnailUrl = data[1];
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
