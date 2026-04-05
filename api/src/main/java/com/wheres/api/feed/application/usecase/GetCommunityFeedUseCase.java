package com.wheres.api.feed.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Stream;

@Service
public class GetCommunityFeedUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final CommunityPostRepository communityPostRepository;
    private final ActivityRepository activityRepository;
    private final AnnouncementRepository announcementRepository;
    private final EventRepository eventRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public GetCommunityFeedUseCase(
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            CommunityPostRepository communityPostRepository,
            ActivityRepository activityRepository,
            AnnouncementRepository announcementRepository,
            EventRepository eventRepository,
            AliasPhotoResolver aliasPhotoResolver) {
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.communityPostRepository = communityPostRepository;
        this.activityRepository = activityRepository;
        this.announcementRepository = announcementRepository;
        this.eventRepository = eventRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    public Page<FeedItem> execute(String aliasName, int page, int size) {
        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        communityAccessService.assertCanViewContent(community);

        int overfetch = (page + 1) * size;
        Pageable overfetchPageable = PageRequest.of(0, overfetch);

        // Fetch all sources
        List<CommunityPost> posts = communityPostRepository
                .findByCommunityId(community.getId(), overfetchPageable).getContent();

        List<Activity> activities = activityRepository
                .findByOwnerAliasName(aliasName, overfetchPageable).getContent();

        List<Announcement> announcements = announcementRepository
                .findListedByOwnerAliasName(aliasName, overfetchPageable).getContent();

        List<Event> events = eventRepository
                .findListedByOwnerAliasName(aliasName, overfetchPageable).getContent();

        // Resolve community photo once
        String communityPhoto = communityRepository.findPhotoUrlByAliasName(aliasName).orElse(null);

        // Build feed items
        List<FeedItem> allItems = new ArrayList<>();

        posts.forEach(p -> allItems.add(postToFeedItem(p, communityPhoto)));
        activities.forEach(a -> allItems.add(activityToFeedItem(a, communityPhoto)));
        announcements.forEach(a -> allItems.add(announcementToFeedItem(a, communityPhoto)));
        events.forEach(e -> allItems.add(eventToFeedItem(e)));

        // Sort by createdAt DESC
        allItems.sort(Comparator.comparing(
                FeedItem::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        // Paginate
        int start = page * size;
        int end = Math.min(start + size, allItems.size());
        List<FeedItem> pageContent = start < allItems.size()
                ? allItems.subList(start, end)
                : List.of();

        return new PageImpl<>(pageContent, PageRequest.of(page, size), allItems.size());
    }

    private FeedItem postToFeedItem(CommunityPost p, String communityPhoto) {
        return FeedItem.builder()
                .slug(p.getSlug())
                .type(FeedItemType.COMMUNITY_POST)
                .title(p.getContent().length() > 120 ? p.getContent().substring(0, 120) + "..." : p.getContent())
                .subtitle(null)
                .thumbnailUrl(null)
                .ownerAliasName(p.getAuthorAliasName())
                .ownerPhotoUrl(communityPhoto)
                .createdAt(p.getCreatedAt())
                .recentEngagement((long) (p.getReactionCount() + p.getCommentCount()))
                .build();
    }

    private FeedItem activityToFeedItem(Activity a, String communityPhoto) {
        String thumbnail = (a.getPhotoUrls() != null && !a.getPhotoUrls().isEmpty())
                ? a.getPhotoUrls().get(0) : null;
        return FeedItem.builder()
                .slug(a.getSlug())
                .type(FeedItemType.ACTIVITY)
                .title(a.getTitle())
                .subtitle(a.isFree() ? "Free" :
                        (a.getPrice() != null ? a.getPrice().toPlainString() + " " + a.getCurrency() : null))
                .thumbnailUrl(thumbnail)
                .ownerAliasName(a.getOwnerAliasName())
                .ownerPhotoUrl(communityPhoto)
                .createdAt(a.getNextOccurrence() != null ? a.getNextOccurrence() : a.getCreatedAt())
                .price(a.isFree() ? null : a.getPrice())
                .currency(a.getCurrency())
                                .isLive(a.isHappeningNow(resolveActivityTimezone(a)))
                .build();
    }

        private ZoneId resolveActivityTimezone(Activity activity) {
                try {
                        var addr = activity.getEffectiveAddress();
                        if (addr != null && addr.getStreet() != null
                                        && addr.getStreet().getCity() != null
                                        && addr.getStreet().getCity().getTimeZone() != null) {
                                return ZoneId.of(addr.getStreet().getCity().getTimeZone().getTimeZone());
                        }
                } catch (Exception ignored) {}
                return ZoneId.systemDefault();
        }

    private FeedItem announcementToFeedItem(Announcement a, String communityPhoto) {
        String thumbnail = (a.getPhotoUrls() != null && !a.getPhotoUrls().isEmpty())
                ? a.getPhotoUrls().get(0) : null;
        return FeedItem.builder()
                .slug(a.getSlug())
                .type(FeedItemType.ANNOUNCEMENT)
                .title(a.getTitle())
                .subtitle(a.getAnnouncementType() != null ? a.getAnnouncementType().name() : null)
                .thumbnailUrl(thumbnail)
                .ownerAliasName(a.getOwnerAliasName())
                .ownerPhotoUrl(communityPhoto)
                .createdAt(a.getCreatedAt())
                .build();
    }

    private FeedItem eventToFeedItem(Event e) {
        return FeedItem.builder()
                .slug(e.getAliasName())
                .type(FeedItemType.EVENT)
                .title(e.getName())
                .subtitle(e.getStartDate() != null ? e.getStartDate().toString() : null)
                .thumbnailUrl(e.getPhotoUrl())
                .ownerAliasName(e.getAliasName())
                .ownerPhotoUrl(e.getPhotoUrl())
                .createdAt(e.getStartDate() != null ? e.getStartDate().toInstant(ZoneOffset.UTC) : null)
                .build();
    }
}
