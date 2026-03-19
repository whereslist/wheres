package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.infrastructure.persistence.AnnouncementEntity;
import com.wheres.api.announcement.infrastructure.persistence.SpringDataAnnouncementRepository;
import com.wheres.api.announcement.infrastructure.mapper.AnnouncementMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NeighborhoodAnnouncementFeedSource implements NeighborhoodFeedSource {

    private final SpringDataAnnouncementRepository announcementRepository;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final AnnouncementMapper announcementMapper;

    public NeighborhoodAnnouncementFeedSource(SpringDataAnnouncementRepository announcementRepository,
                                           AliasPhotoResolver aliasPhotoResolver,
                                           AnnouncementMapper announcementMapper) {
        this.announcementRepository = announcementRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.announcementMapper = announcementMapper;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        List<Announcement> announcements = announcementRepository.findNearbyActive(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit)).stream()
                .map(announcementMapper::toDomain).toList();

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
