package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AnnouncementFeedSource implements FeedSource {

    private final AnnouncementRepository announcementRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public AnnouncementFeedSource(AnnouncementRepository announcementRepository,
                                  AliasPhotoResolver aliasPhotoResolver) {
        this.announcementRepository = announcementRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        List<Announcement> announcements = announcementRepository
                .findActiveListedByOwnerAliasNameIn(context.aliasNames(), limit);

        Map<String, AliasType> photoKeys = new HashMap<>();
        announcements.forEach(a -> {
            String ownerAlias = a.getOwnerAliasName();
            if (ownerAlias != null) {
                AliasType t = a.getOwnerAlias() != null ? a.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(ownerAlias, t);
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return announcements.stream()
                .map(a -> toFeedItem(a, photos))
                .toList();
    }

    private FeedItem toFeedItem(Announcement a, Map<String, String> photos) {
        String thumbnail = (a.getPhotoUrls() != null && !a.getPhotoUrls().isEmpty())
                ? a.getPhotoUrls().get(0) : null;
        String subtitle = a.getAnnouncementType() != null
                ? a.getAnnouncementType().name()
                : null;
        String ownerAliasName = a.getOwnerAliasName();
        String ownerPhotoUrl = photos.get(ownerAliasName);
        return FeedItem.builder()
                .slug(a.getSlug())
                .type(FeedItemType.ANNOUNCEMENT)
                .title(a.getTitle())
                .subtitle(subtitle)
                .thumbnailUrl(thumbnail)
                .ownerAliasName(ownerAliasName)
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(a.getCreatedAt())
                .build();
    }
}
