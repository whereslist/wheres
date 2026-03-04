package com.wheres.api.announcementDocument.infrastructure.persistence;

import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcementDocument.domain.repository.AnnouncementDocumentRepository;
import com.wheres.api.announcementDocument.infrastructure.mapper.AnnouncementDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ElasticsearchAnnouncementDocumentRepository implements AnnouncementDocumentRepository {

    private final SpringDataElasticsearchAnnouncementDocumentRepository springDataRepo;
    private final AnnouncementDocumentMapper announcementDocumentMapper;

    public ElasticsearchAnnouncementDocumentRepository(
            SpringDataElasticsearchAnnouncementDocumentRepository springDataRepo,
            AnnouncementDocumentMapper announcementDocumentMapper) {
        this.springDataRepo = springDataRepo;
        this.announcementDocumentMapper = announcementDocumentMapper;
    }

    @Override
    public void save(Announcement announcement) {
        springDataRepo.save(announcementDocumentMapper.toDocument(announcement));
    }

    @Override
    public void delete(UUID announcementId) {
        springDataRepo.deleteById(announcementId);
    }
}
