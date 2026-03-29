package com.wheres.api.community.infrastructure.persistence;

import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.community.infrastructure.mapper.CommunityMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCommunityRepository implements CommunityRepository {

    private final SpringDataCommunityRepository springDataRepository;
    private final CommunityMapper mapper;

    public JpaCommunityRepository(
            SpringDataCommunityRepository springDataRepository,
            CommunityMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Community save(Community community) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(community)));
    }

    @Override
    public Optional<Community> findById(UUID id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Community> findByAliasName(String aliasName) {
        return springDataRepository.findByAliasEntity_AliasName(aliasName).map(mapper::toDomain);
    }

    @Override
    public List<Community> findByOwnerAccountId(UUID ownerAccountId) {
        return springDataRepository.findByOwnerAccountIdOrderByCreatedAtDesc(ownerAccountId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<String> findPhotoUrlByAliasName(String aliasName) {
        return springDataRepository.findPhotoUrlByAliasName(aliasName);
    }

    @Override
    public Optional<String> findAliasNameById(UUID id) {
        return springDataRepository.findAliasNameById(id);
    }
}
