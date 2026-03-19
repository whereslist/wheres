package com.wheres.api.post.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.post.application.dto.CommentResponseDTO;
import com.wheres.api.post.application.dto.PostResponseDTO;
import com.wheres.api.post.application.dto.PostSummaryDTO;
import com.wheres.api.post.domain.entity.Comment;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PostPresenter {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private final StorageGateway storageGateway;
    private final AliasPhotoResolver aliasPhotoResolver;

    public PostPresenter(StorageGateway storageGateway, AliasPhotoResolver aliasPhotoResolver) {
        this.storageGateway = storageGateway;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    public PostResponseDTO toResponseDTO(Post post, boolean likedByMe) {
        LocalDateTime createdAt = post.getCreatedAt() != null
                ? post.getCreatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;
        LocalDateTime updatedAt = post.getUpdatedAt() != null
                ? post.getUpdatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;

        List<String> photoUrls = post.getPhotoUrls() == null ? List.of() :
                post.getPhotoUrls().stream()
                        .map(this::generateSecurePhotoUrl)
                        .toList();

        String ownerPhotoUrl = resolveOwnerPhoto(post.getOwnerAliasName(), post.getOwnerAliasType());

        return new PostResponseDTO(
                post.getSlug(),
                post.getOwnerAliasName(),
                post.getOwnerAliasType(),
                generateSecurePhotoUrl(ownerPhotoUrl),
                post.getContent(),
                post.getAudienceType(),
                post.getStatus(),
                post.getPlaceAliasName(),
                post.getPlaceName(),
                post.getAddressFormatted(),
                buildAddressResponseDTO(post),
                photoUrls,
                post.getMentionedAliasNames(),
                post.getViewCount(),
                post.getCommentCount(),
                post.getReactionCount(),
                likedByMe,
                createdAt,
                updatedAt
        );
    }

    public Page<PostSummaryDTO> toSummaryPage(Page<Post> page) {
        Map<String, AliasType> photoKeys = new HashMap<>();
        page.getContent().forEach(p -> {
            if (p.getOwnerAliasName() != null && p.getOwnerAliasType() != null) {
                photoKeys.put(p.getOwnerAliasName(), p.getOwnerAliasType());
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);
        return page.map(p -> toSummaryDTO(p, photos));
    }

    public PostSummaryDTO toSummaryDTO(Post post, Map<String, String> resolvedPhotos) {
        LocalDateTime createdAt = post.getCreatedAt() != null
                ? post.getCreatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;
        String photoUrl = null;
        if (post.getPhotoUrls() != null && !post.getPhotoUrls().isEmpty()) {
            photoUrl = generateSecurePhotoUrl(post.getPhotoUrls().get(0));
        }
        String ownerPhotoUrl = resolvedPhotos != null
                ? resolvedPhotos.get(post.getOwnerAliasName()) : null;
        return new PostSummaryDTO(
                post.getSlug(),
                post.getOwnerAliasName(),
                generateSecurePhotoUrl(ownerPhotoUrl),
                post.getContentPreview(),
                photoUrl,
                post.getAudienceType(),
                post.getCommentCount(),
                post.getReactionCount(),
                createdAt
        );
    }

    public Page<CommentResponseDTO> toCommentPage(Page<Comment> page) {
        Map<String, AliasType> photoKeys = new HashMap<>();
        page.getContent().forEach(c -> {
            if (c.getOwnerAliasName() != null && c.getOwnerAliasType() != null) {
                photoKeys.put(c.getOwnerAliasName(), c.getOwnerAliasType());
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);
        return page.map(c -> toCommentDTO(c, photos));
    }

    public CommentResponseDTO toCommentDTO(Comment comment) {
        String ownerPhotoUrl = resolveOwnerPhoto(comment.getOwnerAliasName(), comment.getOwnerAliasType());
        return toCommentDTO(comment, ownerPhotoUrl != null
                ? Map.of(comment.getOwnerAliasName(), ownerPhotoUrl) : Map.of());
    }

    public CommentResponseDTO toCommentDTO(Comment comment, Map<String, String> resolvedPhotos) {
        LocalDateTime createdAt = comment.getCreatedAt() != null
                ? comment.getCreatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;
        String ownerPhotoUrl = resolvedPhotos != null
                ? resolvedPhotos.get(comment.getOwnerAliasName()) : null;
        return new CommentResponseDTO(
                comment.getId().toString(),
                comment.getOwnerAliasName(),
                comment.getOwnerAliasType(),
                generateSecurePhotoUrl(ownerPhotoUrl),
                comment.getContent(),
                createdAt
        );
    }

    private AddressResponseDTO buildAddressResponseDTO(Post post) {
        Address address = post.getAddress();
        if (address == null && post.getPlace() != null) {
            address = post.getPlace().getAddress();
        }
        if (address == null) return null;

        AddressResponseDTO.CountryDTO countryDto = null;
        if (address.getCountry() != null) {
            var locale = LocaleContextHolder.getLocale();
            countryDto = new AddressResponseDTO.CountryDTO(
                    address.getCountry().getCountryCode(),
                    address.getCountry().getCountryCodeAlpha2(),
                    address.getCountry().getName(locale)
            );
        }

        AddressResponseDTO.RegionDTO regionDto = null;
        var region = address.getRegion();
        if (region == null && address.getStreet() != null && address.getStreet().getCity() != null) {
            region = address.getStreet().getCity().getRegion();
        }
        if (region != null) {
            var locale = LocaleContextHolder.getLocale();
            regionDto = new AddressResponseDTO.RegionDTO(
                    region.getRegionShortCode(),
                    region.getName(locale)
            );
        }

        return new AddressResponseDTO(
                address.getId(),
                address.getDisplayAddressOrFallback(),
                address.getLatitude(),
                address.getLongitude(),
                address.getNumber(),
                address.getUnitNumber(),
                countryDto,
                regionDto
        );
    }

    private String resolveOwnerPhoto(String aliasName, AliasType aliasType) {
        if (aliasName == null || aliasType == null) return null;
        return aliasPhotoResolver.resolve(aliasName, aliasType).orElse(null);
    }

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath;
        }
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }
}
