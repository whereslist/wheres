package com.wheres.api.post.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.post.domain.model.AudienceType;
import com.wheres.api.post.domain.model.PostStatus;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "ownerAlias"})
public class Post {

    private UUID id;
    private String slug;
    private UUID ownerAccountId;
    private Alias ownerAlias;

    private String content;

    private AudienceType audienceType;
    private PostStatus status;

    private Place place;
    private Address address;

    private List<String> photoUrls;
    private List<String> mentionedAliasNames;

    private Instant createdAt;
    private Instant updatedAt;
    private long viewCount;
    private long commentCount;
    private long reactionCount;

    public Post(
            UUID id,
            String slug,
            UUID ownerAccountId,
            Alias ownerAlias,
            String content,
            AudienceType audienceType,
            PostStatus status,
            Place place,
            Address address,
            List<String> photoUrls,
            List<String> mentionedAliasNames,
            Instant createdAt,
            Instant updatedAt,
            long viewCount,
            long commentCount,
            long reactionCount) {

        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAlias == null) throw new IllegalArgumentException("ownerAlias cannot be null");
        if (content == null || content.isBlank()) throw new IllegalArgumentException("content cannot be blank");

        this.id = id;
        this.slug = slug;
        this.ownerAccountId = ownerAccountId;
        this.ownerAlias = ownerAlias;
        this.content = content;
        this.audienceType = audienceType != null ? audienceType : AudienceType.NEIGHBORHOOD;
        this.status = status != null ? status : PostStatus.ACTIVE;
        this.place = place;
        this.address = address;
        this.photoUrls = photoUrls != null ? photoUrls : List.of();
        this.mentionedAliasNames = mentionedAliasNames != null ? mentionedAliasNames : List.of();
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        this.viewCount = viewCount;
        this.commentCount = commentCount;
        this.reactionCount = reactionCount;
    }

    public String getOwnerAliasName() {
        return ownerAlias != null ? ownerAlias.getAliasName() : null;
    }

    public AliasType getOwnerAliasType() {
        return ownerAlias != null ? ownerAlias.getAliasType() : null;
    }

    public String getPlaceName() {
        return place != null ? place.getName() : null;
    }

    public String getPlaceAliasName() {
        return place != null ? place.getAliasName() : null;
    }

    public String getAddressFormatted() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff.getDisplayAddressOrFallback();
        }
        return address != null ? address.getDisplayAddressOrFallback() : null;
    }

    public Address getEffectiveAddress() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff;
        }
        return address;
    }

    public void incrementViewCount() {
        this.viewCount++;
    }

    public void incrementCommentCount() {
        this.commentCount++;
    }

    public void decrementCommentCount() {
        if (this.commentCount > 0) this.commentCount--;
    }

    public void incrementReactionCount() {
        this.reactionCount++;
    }

    public void decrementReactionCount() {
        if (this.reactionCount > 0) this.reactionCount--;
    }

    public String getContentPreview() {
        if (content == null) return null;
        return content.length() > 150 ? content.substring(0, 150) + "..." : content;
    }
}
