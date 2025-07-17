package com.whereslist.api.search.infrastructure.persistence;

import com.whereslist.api.search.domain.entity.PersonDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SpringDataPersonSearchRepository extends ElasticsearchRepository<PersonDocument, Long> {
}
