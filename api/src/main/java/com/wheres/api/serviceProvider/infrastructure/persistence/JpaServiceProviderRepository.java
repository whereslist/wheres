package com.wheres.api.serviceProvider.infrastructure.persistence;

import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.serviceProvider.infrastructure.mapper.ServiceProviderMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaServiceProviderRepository implements ServiceProviderRepository {

    private final SpringDataServiceProviderRepository springDataRepository;
    private final ServiceProviderMapper mapper;

    public JpaServiceProviderRepository(
            SpringDataServiceProviderRepository springDataRepository,
            ServiceProviderMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public ServiceProvider save(ServiceProvider profile) {
        ServiceProviderEntity entity = mapper.toEntity(profile);
        setGallery(entity, profile.getGalleryUrls());
        ServiceProviderEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ServiceProvider> findById(UUID id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<ServiceProvider> findByAliasName(String aliasName) {
        return springDataRepository.findByAliasName(aliasName)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ServiceProvider> findByOwnerAccountId(UUID ownerAccountId) {
        return springDataRepository.findByOwnerAccountId(ownerAccountId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByOwnerAccountId(UUID ownerAccountId) {
        return springDataRepository.existsByOwnerAccountId(ownerAccountId);
    }

    @Override
    public List<ServiceProvider> findAll() {
        return springDataRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void delete(ServiceProvider profile) {
        springDataRepository.delete(mapper.toEntity(profile));
    }

    @Override
    public Optional<String> findPhotoUrlByAliasName(String aliasName) {
        return springDataRepository.findPhotoUrlByAliasName(aliasName);
    }

    private void setGallery(ServiceProviderEntity entity, List<String> galleryUrls) {
        if (entity.getGallery() == null) {
            entity.setGallery(new ArrayList<>());
        }
        entity.getGallery().clear();
        if (galleryUrls == null) return;
        for (int i = 0; i < galleryUrls.size(); i++) {
            ServiceProviderPhotoEntity photo = new ServiceProviderPhotoEntity();
            photo.setServiceProvider(entity);
            photo.setUrl(galleryUrls.get(i));
            photo.setDisplayOrder(i);
            entity.getGallery().add(photo);
        }
    }
}
