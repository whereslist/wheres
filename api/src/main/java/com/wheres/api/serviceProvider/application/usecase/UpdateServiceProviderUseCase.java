package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.serviceProvider.application.dto.UpdateServiceProviderRequestDTO;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.event.ServiceProviderSavedEvent;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.UUID;

@Service
public class UpdateServiceProviderUseCase {

    private final ServiceProviderRepository professionalProfileRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final CategoryRepository categoryRepository;

    public UpdateServiceProviderUseCase(
            ServiceProviderRepository professionalProfileRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            CategoryRepository categoryRepository) {
        this.professionalProfileRepository = professionalProfileRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ServiceProvider execute(String aliasName, UpdateServiceProviderRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        ServiceProvider profile = professionalProfileRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("professional profile " + aliasName));

        if (!profile.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to update this professional profile");
        }

        if (dto.name() != null && !dto.name().isBlank()) {
            profile.setName(dto.name());
        }
        if (dto.description() != null) {
            profile.setDescription(dto.description());
        }
        if (dto.tags() != null) {
            profile.setTags(new ArrayList<>(dto.tags()));
        }
        if (dto.photoUrl() != null) {
            profile.setPhotoUrl(dto.photoUrl());
        }
        if (dto.contactInfo() != null) {
            profile.setContactInfo(new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails()));
        }
        if (dto.address() != null) {
            profile.setAddress(findOrCreateAddressUseCase.execute(dto.address()));
        }
        if (dto.about() != null) {
            profile.setAbout(dto.about());
        }
        if (dto.categoryId() != null) {
            profile.setCategory(categoryRepository.findById(dto.categoryId()).orElse(null));
        }
        if (dto.experienceYears() != null) {
            profile.setExperienceYears(dto.experienceYears());
        }
        if (dto.languages() != null) {
            profile.setLanguages(new ArrayList<>(dto.languages()));
        }
        if (dto.socialLinks() != null) {
            profile.setSocialLinks(new LinkedHashMap<>(dto.socialLinks()));
        }
        if (dto.availabilityNote() != null) {
            profile.setAvailabilityNote(dto.availabilityNote());
        }
        if (dto.responseTimeNote() != null) {
            profile.setResponseTimeNote(dto.responseTimeNote());
        }
        if (dto.galleryUrls() != null) {
            profile.setGalleryUrls(new ArrayList<>(dto.galleryUrls()));
        }

        if (dto.startingPrice() != null) {
            profile.setStartingPrice(dto.startingPrice());
        }

        ServiceProvider saved = professionalProfileRepository.save(profile);
        eventPublisher.publishEvent(new ServiceProviderSavedEvent(saved));
        return saved;
    }
}
