package com.wheres.api.search.infrastructure.persistence;

import com.wheres.api.search.domain.entity.PersonDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SpringDataPersonSearchRepository extends ElasticsearchRepository<PersonDocument, Long> {
}
