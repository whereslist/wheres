package com.wheres.api;

import com.wheres.api.search.infrastructure.persistence.SpringDataElasticsearchPersonRepository;
import com.wheres.api.search.infrastructure.persistence.SpringDataElasticsearchPlaceRepository;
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
    private SpringDataElasticsearchPersonRepository springDataElasticsearchPersonRepository;
    @MockitoBean
    private SpringDataElasticsearchPlaceRepository springDataElasticsearchPlaceRepository;
    @MockitoBean
    private StorageGateway storageGateway;

    @Test
    void contextLoads() {
    }

}
