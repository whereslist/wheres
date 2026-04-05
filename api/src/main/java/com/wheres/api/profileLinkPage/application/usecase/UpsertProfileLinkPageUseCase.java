package com.wheres.api.profileLinkPage.application.usecase;

import com.wheres.api.profileLinkPage.application.dto.UpsertProfileLinkPageItemRequestDTO;
import com.wheres.api.profileLinkPage.application.dto.UpsertProfileLinkPageRequestDTO;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPageItem;
import com.wheres.api.profileLinkPage.domain.model.ProfileLinkItemType;
import com.wheres.api.profileLinkPage.domain.repository.ProfileLinkPageRepository;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class UpsertProfileLinkPageUseCase {

    private static final int MAX_ITEMS = 20;

    private final ResolveEditableAliasUseCase resolveEditableAliasUseCase;
    private final ProfileLinkPageRepository profileLinkPageRepository;

    public UpsertProfileLinkPageUseCase(ResolveEditableAliasUseCase resolveEditableAliasUseCase,
                                        ProfileLinkPageRepository profileLinkPageRepository) {
        this.resolveEditableAliasUseCase = resolveEditableAliasUseCase;
        this.profileLinkPageRepository = profileLinkPageRepository;
    }

    public ProfileLinkPage execute(String aliasName, UpsertProfileLinkPageRequestDTO dto) {
        var alias = resolveEditableAliasUseCase.execute(aliasName);

        List<UpsertProfileLinkPageItemRequestDTO> requestedItems = dto.items() == null ? List.of() : dto.items();
        if (requestedItems.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Maximum " + MAX_ITEMS + " items are allowed");
        }

        ProfileLinkPage page = profileLinkPageRepository.findByAliasId(alias.getId())
                .orElseGet(() -> ProfileLinkPage.builder().alias(alias).items(new ArrayList<>()).build());

        page.setTitle(dto.title());
        page.setSubtitle(dto.subtitle());
        page.setPublished(Boolean.TRUE.equals(dto.isPublished()));
        page.setItems(normalizeItems(requestedItems));

        return profileLinkPageRepository.save(page);
    }

    private List<ProfileLinkPageItem> normalizeItems(List<UpsertProfileLinkPageItemRequestDTO> requestedItems) {
        List<UpsertProfileLinkPageItemRequestDTO> sorted = new ArrayList<>(requestedItems).stream()
                .sorted(Comparator.comparing(item -> item.position() == null ? Integer.MAX_VALUE : item.position()))
                .toList();

        List<ProfileLinkPageItem> items = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            UpsertProfileLinkPageItemRequestDTO item = sorted.get(i);
            validateItem(item);

            items.add(ProfileLinkPageItem.builder()
                    .type(item.type())
                    .label(item.label().trim())
                    .url(item.url() == null ? null : item.url().trim())
                    .entityType(item.entityType())
                    .entityAliasOrSlug(item.entityAliasOrSlug() == null ? null : item.entityAliasOrSlug().trim())
                    .position(i)
                    .active(item.isActive() == null || item.isActive())
                    .build());
        }

        return items;
    }

    private void validateItem(UpsertProfileLinkPageItemRequestDTO item) {
        if (item.type() == ProfileLinkItemType.EXTERNAL_LINK) {
            if (item.url() == null || item.url().isBlank()) {
                throw new IllegalArgumentException("url is required for EXTERNAL_LINK");
            }
            validateHttpsUrl(item.url());
            return;
        }

        if (item.entityType() == null) {
            throw new IllegalArgumentException("entityType is required for INTERNAL_ENTITY");
        }
        if (item.entityAliasOrSlug() == null || item.entityAliasOrSlug().isBlank()) {
            throw new IllegalArgumentException("entityAliasOrSlug is required for INTERNAL_ENTITY");
        }
    }

    private void validateHttpsUrl(String rawUrl) {
        try {
            URI uri = URI.create(rawUrl.trim());
            if (uri.getScheme() == null || !"https".equalsIgnoreCase(uri.getScheme())) {
                throw new IllegalArgumentException("Only https URLs are allowed");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("Invalid URL host");
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid URL", ex);
        }
    }
}
