package com.wheres.api.config;

import com.wheres.api.eventDocument.infrastructure.persistence.SpringDataElasticsearchEventDocumentRepository;
import com.wheres.api.geocoding.infrastructure.gateway.MapboxClient;
import com.wheres.api.personDocument.infrastructure.persistence.SpringDataElasticsearchPersonDocumentRepository;
import com.wheres.api.placeDocument.infrastructure.infrastructure.persistence.SpringDataElasticsearchPlaceDocumentRepository;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;

@Configuration
public class TestApplicationConfig {

    // Mock Elasticsearch repositories
    @MockBean
    private SpringDataElasticsearchPersonDocumentRepository springDataElasticsearchPersonDocumentRepository;
    @MockBean
    private SpringDataElasticsearchPlaceDocumentRepository springDataElasticsearchPlaceDocumentRepository;
    @MockBean
    private SpringDataElasticsearchEventDocumentRepository springDataElasticsearchEventDocumentRepository;

    // Mock Elasticsearch templates if needed (though mocking repositories usually suffices)
    @MockBean
    private ElasticsearchTemplate elasticsearchTemplate;

    // Mock Mapbox client
    @MockBean
    private MapboxClient mapboxClient;

    // Add other problematic external dependencies here as @MockBean
}
