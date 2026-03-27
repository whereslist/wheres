package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.serviceProvider.application.dto.CreateServiceProviderRequestDTO;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.domain.entity.Profile;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.event.ServiceProviderSavedEvent;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.UUID;

@Service
public class CreateServiceProviderUseCase {

    private final ServiceProviderRepository professionalProfileRepository;
    private final AliasRepository aliasRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final CategoryRepository categoryRepository;

    public CreateServiceProviderUseCase(
            ServiceProviderRepository professionalProfileRepository,
            AliasRepository aliasRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            CategoryRepository categoryRepository) {
        this.professionalProfileRepository = professionalProfileRepository;
        this.aliasRepository = aliasRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ServiceProvider execute(CreateServiceProviderRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Service provider payload is required");
        }
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        if (professionalProfileRepository.existsByOwnerAccountId(accountId)) {
            throw new IllegalStateException("A professional profile already exists for this account");
        }

        if (dto.address() == null) {
            throw new IllegalArgumentException("Location is required for service provider profiles");
        }
        Address address = findOrCreateAddressUseCase.execute(dto.address());

        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new RecordNotFoundException(dto.categoryId().toString()));

        String aliasName = generateUniqueAliasName(dto.name());
        Alias alias = new Alias(UUID.randomUUID(), aliasName, AliasType.SERVICE_PROVIDER);

        ServiceProvider profile = ServiceProvider.builder()
                .id(UUID.randomUUID())
                .ownerAccountId(accountId)
                .profile(new Profile(dto.name(), dto.description(), dto.photoUrl()))
                .alias(alias)
                .category(category)
                .tags(dto.tags() != null ? new ArrayList<>(dto.tags()) : new ArrayList<>())
                .galleryUrls(dto.galleryUrls() != null ? new ArrayList<>(dto.galleryUrls()) : new ArrayList<>())
                .contactInfo(dto.contactInfo() != null
                        ? new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails())
                        : new ContactInfo())
                .address(address)
                .experienceYears(dto.experienceYears())
                .languages(dto.languages() != null ? new ArrayList<>(dto.languages()) : new ArrayList<>())
                .socialLinks(dto.socialLinks() != null ? new LinkedHashMap<>(dto.socialLinks()) : new LinkedHashMap<>())
                .availabilityNote(dto.availabilityNote())
                .responseTimeNote(dto.responseTimeNote())
                .verified(false)
                .startingPrice(dto.startingPrice())
                .build();

        ServiceProvider saved = professionalProfileRepository.save(profile);
        eventPublisher.publishEvent(new ServiceProviderSavedEvent(saved));
        return saved;
    }

    private String generateUniqueAliasName(String name) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .trim()
                .replaceAll("\\s+", "-");
        if (base.length() < 3) base = base + "-pro";
        if (base.length() > 44) base = base.substring(0, 44);
        if (!aliasRepository.existsByAliasName(base)) return base;
        String candidate = base + "-" + UUID.randomUUID().toString().substring(0, 6);
        return candidate.length() > 50 ? candidate.substring(0, 50) : candidate;
    }
}
