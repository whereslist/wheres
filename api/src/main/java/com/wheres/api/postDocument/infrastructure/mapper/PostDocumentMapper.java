package com.wheres.api.postDocument.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.postDocument.domain.entity.PostDocument;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class PostDocumentMapper {

    public PostDocument toDocument(Post post) {
        String photoUrl = post.getPhotoUrls() != null && !post.getPhotoUrls().isEmpty()
                ? post.getPhotoUrls().get(0) : null;

        GeoPoint location = null;
        Address eff = post.getEffectiveAddress();
        if (eff != null && eff.getLatitude() != null && eff.getLongitude() != null) {
            location = new GeoPoint(eff.getLatitude().doubleValue(), eff.getLongitude().doubleValue());
        }

        return new PostDocument(
                post.getId(),
                post.getSlug(),
                post.getOwnerAliasName(),
                post.getContentPreview(),
                photoUrl,
                post.getAudienceType() != null ? post.getAudienceType().name() : null,
                post.getMentionedAliasNames(),
                post.getAddressFormatted(),
                formatInstant(post.getCreatedAt()),
                post.getCommentCount(),
                post.getReactionCount(),
                location
        );
    }

    private String formatInstant(Instant instant) {
        if (instant == null) return null;
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
