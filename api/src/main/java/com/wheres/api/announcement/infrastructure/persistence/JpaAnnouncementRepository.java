package com.wheres.api.announcement.infrastructure.persistence;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.announcement.infrastructure.mapper.AnnouncementMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JpaAnnouncementRepository implements AnnouncementRepository {

    private final SpringDataAnnouncementRepository springDataAnnouncementRepository;
    private final AnnouncementMapper announcementMapper;

    public JpaAnnouncementRepository(
            SpringDataAnnouncementRepository springDataAnnouncementRepository,
            AnnouncementMapper announcementMapper) {
        this.springDataAnnouncementRepository = springDataAnnouncementRepository;
        this.announcementMapper = announcementMapper;
    }

    @Override
    public Announcement save(Announcement announcement) {
        AnnouncementEntity entity = announcementMapper.toEntity(announcement);
        setPhotos(entity, announcement.getPhotoUrls());
        AnnouncementEntity saved = springDataAnnouncementRepository.save(entity);
        return announcementMapper.toDomain(saved);
    }

    @Override
    public Optional<Announcement> findBySlug(String slug) {
        return springDataAnnouncementRepository.findBySlug(slug)
                .map(announcementMapper::toDomain);
    }

    @Override
    public Page<Announcement> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable) {
        return springDataAnnouncementRepository
                .findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByCreatedAtDesc(ownerAliasName, pageable)
                .map(announcementMapper::toDomain);
    }

    @Override
    public Page<Announcement> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable) {
        return springDataAnnouncementRepository
                .findByOwnerAccountIdOrderByCreatedAtDesc(ownerAccountId, pageable)
                .map(announcementMapper::toDomain);
    }

    @Override
    public Page<Announcement> findAllActive(Pageable pageable) {
        return springDataAnnouncementRepository.findAllActive(pageable)
                .map(announcementMapper::toDomain);
    }

    @Override
    public Page<Announcement> findAllActiveByQuery(String query, Pageable pageable) {
        return springDataAnnouncementRepository.findAllActiveByQuery(query, pageable)
                .map(announcementMapper::toDomain);
    }

    @Override
    public List<Announcement> findAll() {
        return springDataAnnouncementRepository.findAll().stream()
                .map(announcementMapper::toDomain)
                .toList();
    }

    @Override
    public List<Announcement> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataAnnouncementRepository.findActiveListedByOwnerAliasNameIn(aliasNames, Pageable.ofSize(limit))
                .stream()
                .map(announcementMapper::toDomain)
                .toList();
    }

    @Override
    public void delete(Announcement announcement) {
        springDataAnnouncementRepository.findBySlug(announcement.getSlug())
                .ifPresent(springDataAnnouncementRepository::delete);
    }

    private void setPhotos(AnnouncementEntity entity, List<String> photoUrls) {
        if (entity.getPhotos() == null) {
            entity.setPhotos(new ArrayList<>());
        }
        entity.getPhotos().clear();
        if (photoUrls == null) return;
        for (int i = 0; i < photoUrls.size(); i++) {
            AnnouncementPhotoEntity photo = new AnnouncementPhotoEntity();
            photo.setAnnouncement(entity);
            photo.setUrl(photoUrls.get(i));
            photo.setDisplayOrder(i);
            entity.getPhotos().add(photo);
        }
    }
}
