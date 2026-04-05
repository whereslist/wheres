package com.wheres.api.profileLinkPage.infrastructure.presenter;

import com.wheres.api.profileLinkPage.application.dto.ProfileLinkPageItemResponseDTO;
import com.wheres.api.profileLinkPage.application.dto.ProfileLinkPageResponseDTO;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPageItem;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkEntityType;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkItemType;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ProfileLinkPagePresenter {

    public ProfileLinkPageResponseDTO toPublicResponseDTO(ProfileLinkPage page) {
        List<ProfileLinkPageItemResponseDTO> items = page.getItems() == null
                ? List.of()
                : page.getItems().stream()
                .filter(ProfileLinkPageItem::isActive)
                .sorted(Comparator.comparing(ProfileLinkPageItem::getPosition, Comparator.nullsLast(Integer::compareTo)))
                .map(this::toResponseItem)
                .toList();

        return new ProfileLinkPageResponseDTO(
                page.getId(),
                page.getAlias() != null ? page.getAlias().getAliasName() : null,
                page.getTitle(),
                page.getSubtitle(),
                page.isPublished(),
                items,
                page.getUpdatedAt()
        );
    }

    public ProfileLinkPageResponseDTO toEditableResponseDTO(ProfileLinkPage page) {
        List<ProfileLinkPageItemResponseDTO> items = page.getItems() == null
                ? List.of()
                : page.getItems().stream()
                .sorted(Comparator.comparing(ProfileLinkPageItem::getPosition, Comparator.nullsLast(Integer::compareTo)))
                .map(this::toResponseItem)
                .toList();

        return new ProfileLinkPageResponseDTO(
                page.getId(),
                page.getAlias() != null ? page.getAlias().getAliasName() : null,
                page.getTitle(),
                page.getSubtitle(),
                page.isPublished(),
                items,
                page.getUpdatedAt()
        );
    }

    private ProfileLinkPageItemResponseDTO toResponseItem(ProfileLinkPageItem item) {
        return new ProfileLinkPageItemResponseDTO(
                item.getId(),
                item.getType(),
                item.getLabel(),
                item.getUrl(),
                item.getEntityType(),
                item.getEntityAliasOrSlug(),
                item.getPosition(),
                item.isActive(),
                resolveDestinationPath(item)
        );
    }

    private String resolveDestinationPath(ProfileLinkPageItem item) {
        if (item.getType() == ProfileLinkItemType.EXTERNAL_LINK) {
            return item.getUrl();
        }
        if (item.getEntityType() == null || item.getEntityAliasOrSlug() == null || item.getEntityAliasOrSlug().isBlank()) {
            return null;
        }

        String ref = item.getEntityAliasOrSlug();
        return switch (item.getEntityType()) {
            case PRODUCT -> "/items/" + ref;
            case SERVICE -> "/services/" + ref;
            case ANNOUNCEMENT -> "/announcements/" + ref;
            case ACTIVITY -> "/activities/" + ref;
            case POST -> "/post/" + ref;
            case PERSON, SERVICE_PROVIDER, PLACE, EVENT, COMMUNITY -> "/" + ref;
        };
    }
}
