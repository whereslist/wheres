package com.wheres.api;

import com.wheres.api.personDocument.infrastructure.persistence.SpringDataElasticsearchPersonDocumentRepository;
import com.wheres.api.placeDocument.infrastructure.infrastructure.persistence.SpringDataElasticsearchPlaceDocumentRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class WheresApplicationTests {

    @MockitoBean
    private RedisIndexedSessionRepository redisIndexedSessionRepository;
    @MockitoBean
    private SpringDataElasticsearchPersonDocumentRepository springDataElasticsearchPersonDocumentRepository;
    @MockitoBean
    private SpringDataElasticsearchPlaceDocumentRepository springDataElasticsearchPlaceDocumentRepository;
    @MockitoBean
    private StorageGateway storageGateway;

    @Test
    void contextLoads() {
    }

}
