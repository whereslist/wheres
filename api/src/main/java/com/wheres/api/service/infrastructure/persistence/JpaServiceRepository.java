package com.wheres.api.service.infrastructure.persistence;

import com.wheres.api.service.application.dto.ServiceListingFilter;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.service.infrastructure.mapper.ServiceMapper;
import com.wheres.api.service.infrastructure.persistence.ServiceSpecifications;
import com.wheres.api.shared.feature.infrastructure.mapper.AvailabilityMapper;
import com.wheres.api.shared.feature.infrastructure.persistence.AvailabilityRuleEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.AvailabilityRuleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JpaServiceRepository implements ServiceRepository {

    private static final String OWNER_TYPE = "SERVICE";

    private final SpringDataServiceRepository springDataServiceRepository;
    private final ServiceMapper serviceMapper;
    private final AvailabilityRuleRepository availabilityRuleRepository;
    private final AvailabilityMapper availabilityMapper;

    public JpaServiceRepository(SpringDataServiceRepository springDataServiceRepository,
                                ServiceMapper serviceMapper,
                                AvailabilityRuleRepository availabilityRuleRepository,
                                AvailabilityMapper availabilityMapper) {
        this.springDataServiceRepository = springDataServiceRepository;
        this.serviceMapper = serviceMapper;
        this.availabilityRuleRepository = availabilityRuleRepository;
        this.availabilityMapper = availabilityMapper;
    }

    @Override
    public Service save(Service service) {
        ServiceEntity entity = serviceMapper.toEntity(service);
        setPhotos(entity, service.getPhotoUrls());
        ServiceEntity saved = springDataServiceRepository.save(entity);

        // Persist availability rules (replace-all strategy)
        if (service.getAvailabilityRules() != null) {
            availabilityRuleRepository.deleteByOwnerIdAndOwnerType(saved.getId(), OWNER_TYPE);
            availabilityRuleRepository.flush();
            List<AvailabilityRuleEntity> ruleEntities = service.getAvailabilityRules().stream()
                    .map(rule -> availabilityMapper.toEntity(rule, saved.getId(), OWNER_TYPE))
                    .toList();
            availabilityRuleRepository.saveAll(ruleEntities);
        }

        return toDomainWithRules(saved);
    }

    @Override
    public Optional<Service> findBySlug(String slug) {
        return springDataServiceRepository.findBySlug(slug)
                .map(this::toDomainWithRules);
    }

    @Override
    public Page<Service> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable) {
        return springDataServiceRepository
                .findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByCreatedAtDesc(ownerAliasName, pageable)
                .map(this::toDomainWithRules);
    }

    @Override
    public Page<Service> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable, ServiceListingFilter filter) {
        var spec = ServiceSpecifications.listedByOwnerAliasWithFilter(ownerAliasName, filter);
        return springDataServiceRepository.findAll(spec, pageable)
                .map(this::toDomainWithRules);
    }

    @Override
    public Page<Service> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable) {
        return springDataServiceRepository
                .findByOwnerAccountIdOrderByCreatedAtDesc(ownerAccountId, pageable)
                .map(this::toDomainWithRules);
    }

    @Override
    public Page<Service> findAllActive(Pageable pageable) {
        return springDataServiceRepository.findAllActive(pageable)
                .map(this::toDomainWithRules);
    }

    @Override
    public Page<Service> findAllActiveByQuery(String query, Pageable pageable) {
        return springDataServiceRepository.findAllActiveByQuery(query, pageable)
                .map(this::toDomainWithRules);
    }

    @Override
    public List<Service> findAll() {
        return springDataServiceRepository.findAll().stream()
                .map(this::toDomainWithRules)
                .toList();
    }

    @Override
    public List<Service> findActiveListedByOwnerAliasNameIn(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataServiceRepository.findActiveListedByOwnerAliasNameIn(aliasNames, Pageable.ofSize(limit))
                .stream()
                .map(this::toDomainWithRules)
                .toList();
    }

    @Override
    public Optional<String> findPhotoUrlBySlug(String slug) {
        return springDataServiceRepository.findFirstPhotoUrlBySlug(slug);
    }

    @Override
    public Map<String, String[]> findTitleAndPhotoBySlugIn(Collection<String> slugs) {
        if (slugs == null || slugs.isEmpty()) return Map.of();
        var result = new java.util.HashMap<String, String[]>();
        springDataServiceRepository.findTitleAndPhotoBySlugIn(slugs)
                .forEach(row -> result.put((String) row[0], new String[]{(String) row[1], (String) row[2]}));
        return result;
    }

    @Override
    public List<Service> findAllByOwnerAliasName(String ownerAliasName) {
        return springDataServiceRepository.findAllByOwnerAliasName(ownerAliasName)
                .stream()
                .map(this::toDomainWithRules)
                .toList();
    }

    @Override
    public void delete(Service service) {
        springDataServiceRepository.findBySlug(service.getSlug())
                .ifPresent(springDataServiceRepository::delete);
    }

    private Service toDomainWithRules(ServiceEntity entity) {
        Service service = serviceMapper.toDomain(entity);
        var ruleEntities = availabilityRuleRepository.findByOwnerIdAndOwnerType(entity.getId(), OWNER_TYPE);
        service.setAvailabilityRules(availabilityMapper.toDomainRules(ruleEntities));
        return service;
    }

    private void setPhotos(ServiceEntity entity, List<String> photoUrls) {
        if (entity.getPhotos() == null) {
            entity.setPhotos(new ArrayList<>());
        }
        entity.getPhotos().clear();
        if (photoUrls == null) return;
        for (int i = 0; i < photoUrls.size(); i++) {
            ServicePhotoEntity photo = new ServicePhotoEntity();
            photo.setService(entity);
            photo.setUrl(photoUrls.get(i));
            photo.setDisplayOrder(i);
            entity.getPhotos().add(photo);
        }
    }
}
