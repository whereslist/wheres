package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PostFeedSource implements FeedSource {

    private final PostRepository postRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public PostFeedSource(PostRepository postRepository, AliasPhotoResolver aliasPhotoResolver) {
        this.postRepository = postRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        List<Post> posts = postRepository
                .findActiveByOwnerAliasNameIn(context.aliasNames(), limit);

        Map<String, AliasType> photoKeys = new HashMap<>();
        posts.forEach(p -> {
            String ownerAlias = p.getOwnerAliasName();
            if (ownerAlias != null) {
                AliasType t = p.getOwnerAlias() != null ? p.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(ownerAlias, t);
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return posts.stream()
                .map(p -> toFeedItem(p, photos))
                .toList();
    }

    private FeedItem toFeedItem(Post p, Map<String, String> photos) {
        String thumbnail = (p.getPhotoUrls() != null && !p.getPhotoUrls().isEmpty())
                ? p.getPhotoUrls().get(0) : null;
        String ownerAliasName = p.getOwnerAliasName();
        String ownerPhotoUrl = photos.get(ownerAliasName);
        return FeedItem.builder()
                .slug(p.getSlug())
                .type(FeedItemType.POST)
                .title(p.getContentPreview())
                .subtitle(p.getAudienceType() != null ? p.getAudienceType().name() : null)
                .thumbnailUrl(thumbnail)
                .ownerAliasName(ownerAliasName)
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(p.getCreatedAt())
                .build();
    }
}
