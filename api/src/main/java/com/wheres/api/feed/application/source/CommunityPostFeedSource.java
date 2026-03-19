package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CommunityPostFeedSource implements CommunityFeedSource {

    private final PostRepository postRepository;

    public CommunityPostFeedSource(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        List<Post> posts = postRepository.findNearbyActive(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                limit);

        return posts.stream()
                .map(this::toFeedItem)
                .toList();
    }

    private FeedItem toFeedItem(Post p) {
        String thumbnail = (p.getPhotoUrls() != null && !p.getPhotoUrls().isEmpty())
                ? p.getPhotoUrls().get(0) : null;
        return FeedItem.builder()
                .slug(p.getSlug())
                .type(FeedItemType.POST)
                .title(p.getContentPreview())
                .subtitle(p.getOwnerAliasName())
                .thumbnailUrl(thumbnail)
                .ownerAliasName(p.getOwnerAliasName())
                .createdAt(p.getCreatedAt())
                .recentEngagement(p.getReactionCount() + p.getCommentCount())
                .build();
    }
}
