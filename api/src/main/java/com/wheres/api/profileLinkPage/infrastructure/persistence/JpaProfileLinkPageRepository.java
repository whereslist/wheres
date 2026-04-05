package com.wheres.api.profileLinkPage.infrastructure.persistence;

import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPageItem;
import com.wheres.api.profileLinkPage.domain.repository.ProfileLinkPageRepository;
import com.wheres.api.profileLinkPage.infrastructure.mapper.ProfileLinkPageMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaProfileLinkPageRepository implements ProfileLinkPageRepository {

    private final SpringDataProfileLinkPageRepository springDataProfileLinkPageRepository;
    private final ProfileLinkPageMapper profileLinkPageMapper;

    public JpaProfileLinkPageRepository(SpringDataProfileLinkPageRepository springDataProfileLinkPageRepository,
                                        ProfileLinkPageMapper profileLinkPageMapper) {
        this.springDataProfileLinkPageRepository = springDataProfileLinkPageRepository;
        this.profileLinkPageMapper = profileLinkPageMapper;
    }

    @Override
    public Optional<ProfileLinkPage> findByAliasName(String aliasName) {
        return springDataProfileLinkPageRepository.findByAliasName(aliasName)
                .map(profileLinkPageMapper::toDomain);
    }

    @Override
    public Optional<ProfileLinkPage> findByAliasId(UUID aliasId) {
        return springDataProfileLinkPageRepository.findByAliasEntity_Id(aliasId)
                .map(profileLinkPageMapper::toDomain);
    }

    @Override
    @Transactional
    public ProfileLinkPage save(ProfileLinkPage page) {
        ProfileLinkPageEntity entity = springDataProfileLinkPageRepository
                .findByAliasEntity_Id(page.getAlias().getId())
                .orElseGet(() -> {
                    ProfileLinkPageEntity created = new ProfileLinkPageEntity();
                    created.setAliasEntity(profileLinkPageMapper.toEntity(page).getAliasEntity());
                    return created;
                });

        entity.setTitle(page.getTitle());
        entity.setSubtitle(page.getSubtitle());
        entity.setPublished(page.isPublished());

        entity.getItems().clear();
        List<ProfileLinkPageItem> domainItems = page.getItems() == null ? List.of() : page.getItems();
        List<ProfileLinkPageItemEntity> persistedItems = new ArrayList<>();
        for (ProfileLinkPageItem item : domainItems) {
            ProfileLinkPageItemEntity itemEntity = profileLinkPageMapper.toEntity(item);
            itemEntity.setPage(entity);
            persistedItems.add(itemEntity);
        }
        entity.getItems().addAll(persistedItems);

        ProfileLinkPageEntity saved = springDataProfileLinkPageRepository.save(entity);
        return profileLinkPageMapper.toDomain(saved);
    }
}
