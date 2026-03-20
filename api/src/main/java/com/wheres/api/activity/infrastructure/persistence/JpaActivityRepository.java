package com.wheres.api.activity.infrastructure.persistence;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.activity.infrastructure.mapper.ActivityMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JpaActivityRepository implements ActivityRepository {

    private final SpringDataActivityRepository springData;
    private final ActivityMapper mapper;

    public JpaActivityRepository(SpringDataActivityRepository springData, ActivityMapper mapper) {
        this.springData = springData;
        this.mapper = mapper;
    }

    @Override
    public Activity save(Activity activity) {
        ActivityEntity entity = mapper.toEntity(activity);
        // Set back-references on schedule children
        if (entity.getSchedules() != null) {
            entity.getSchedules().forEach(s -> s.setActivity(entity));
        }
        ActivityEntity saved = springData.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Activity> findBySlug(String slug) {
        return springData.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public Optional<UUID> findIdBySlug(String slug) {
        return springData.findIdBySlug(slug);
    }

    @Override
    public Page<Activity> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable) {
        return springData.findByOwnerAccountIdOrderByNextOccurrenceAsc(ownerAccountId, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Activity> findByPlaceAliasName(String placeAliasName, Pageable pageable) {
        return springData.findByPlaceAliasName(placeAliasName, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<Activity> findByOwnerAliasName(String ownerAliasName, Pageable pageable) {
        return springData.findByOwnerAliasName(ownerAliasName, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public List<Activity> findActiveByOwnerAliasNameIn(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springData.findActiveByOwnerAliasNameIn(aliasNames, Pageable.ofSize(limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Activity> findAll() {
        return springData.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void delete(Activity activity) {
        springData.findBySlug(activity.getSlug())
                .ifPresent(springData::delete);
    }
}
