package com.wheres.api.activityDocument.infrastructure.persistence;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activityDocument.domain.repository.ActivityDocumentRepository;
import com.wheres.api.activityDocument.infrastructure.mapper.ActivityDocumentMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ElasticsearchActivityDocumentRepository implements ActivityDocumentRepository {

    private final SpringDataElasticsearchActivityDocumentRepository springDataRepository;
    private final ActivityDocumentMapper activityDocumentMapper;

    public ElasticsearchActivityDocumentRepository(
            SpringDataElasticsearchActivityDocumentRepository springDataRepository,
            ActivityDocumentMapper activityDocumentMapper) {
        this.springDataRepository = springDataRepository;
        this.activityDocumentMapper = activityDocumentMapper;
    }

    @Override
    public void save(Activity activity) {
        springDataRepository.save(activityDocumentMapper.toDocument(activity));
    }

    @Override
    public void delete(UUID activityId) {
        springDataRepository.deleteById(activityId);
    }
}
