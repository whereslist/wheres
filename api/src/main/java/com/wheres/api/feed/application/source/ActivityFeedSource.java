package com.wheres.api.feed.application.source;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ActivityFeedSource implements FeedSource {

    private final ActivityRepository activityRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public ActivityFeedSource(ActivityRepository activityRepository,
                              AliasPhotoResolver aliasPhotoResolver) {
        this.activityRepository = activityRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        List<Activity> activities = activityRepository
                .findActiveByOwnerAliasNameIn(context.aliasNames(), limit);

        Map<String, AliasType> photoKeys = new HashMap<>();
        activities.forEach(a -> {
            String ownerAlias = a.getOwnerAliasName();
            if (ownerAlias != null) {
                AliasType t = a.getOwnerAlias() != null ? a.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(ownerAlias, t);
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return activities.stream()
                .map(a -> toFeedItem(a, photos))
                .toList();
    }

    private FeedItem toFeedItem(Activity a, Map<String, String> photos) {
        String thumbnail = (a.getPhotoUrls() != null && !a.getPhotoUrls().isEmpty())
                ? a.getPhotoUrls().get(0) : null;
        String subtitle = a.isFree() ? "Free" :
                (a.getPrice() != null ? a.getPrice().toPlainString() + " " + a.getCurrency() : null);
        String ownerAliasName = a.getOwnerAliasName();
        String ownerPhotoUrl = photos.get(ownerAliasName);
        return FeedItem.builder()
                .slug(a.getSlug())
                .type(FeedItemType.ACTIVITY)
                .title(a.getTitle())
                .subtitle(subtitle)
                .thumbnailUrl(thumbnail)
                .ownerAliasName(ownerAliasName)
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(a.getNextOccurrence() != null ? a.getNextOccurrence() : a.getCreatedAt())
                .price(a.isFree() ? null : a.getPrice())
                .currency(a.getCurrency())
                .build();
    }
}
