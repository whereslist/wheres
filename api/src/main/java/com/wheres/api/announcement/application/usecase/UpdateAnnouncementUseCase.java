package com.wheres.api.announcement.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.announcement.application.dto.UpdateAnnouncementRequestDTO;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.event.AnnouncementSavedEvent;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class UpdateAnnouncementUseCase {

    private final AnnouncementRepository announcementRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final EventRepository eventRepository;
    private final CommunityRepository communityRepository;

    public UpdateAnnouncementUseCase(
            AnnouncementRepository announcementRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher,
            PlaceRepository placeRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            PersonRepository personRepository,
            AliasRepository aliasRepository,
            EventRepository eventRepository,
            CommunityRepository communityRepository) {
        this.announcementRepository = announcementRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.placeRepository = placeRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.personRepository = personRepository;
        this.aliasRepository = aliasRepository;
        this.eventRepository = eventRepository;
        this.communityRepository = communityRepository;
    }

    public Announcement execute(String slug, UpdateAnnouncementRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Announcement announcement = announcementRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!announcement.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to update this announcement");
        }

        if (dto.title() != null && !dto.title().isBlank()) announcement.setTitle(dto.title());
        if (dto.description() != null) announcement.setDescription(dto.description());
        if (dto.announcementType() != null) announcement.setAnnouncementType(dto.announcementType());

        if (dto.ownerAliasName() != null) {
            Alias newAlias = dto.ownerAliasName().isBlank()
                    ? personRepository.findByAccountId(accountId)
                            .map(Person::getAlias)
                            .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId))
                    : resolveAndValidateAlias(dto.ownerAliasName(), accountId);
            announcement.setOwnerAlias(newAlias);
        }

        if (dto.placeId() != null || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank())) {
            Place place = dto.placeId() != null
                    ? placeRepository.findById(dto.placeId()).orElse(null)
                    : placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
            if (place == null) {
                throw new IllegalArgumentException("Selected place was not found");
            }
            if (place.getEffectiveAddress() == null
                    || place.getEffectiveAddress().getLatitude() == null
                    || place.getEffectiveAddress().getLongitude() == null) {
                throw new IllegalArgumentException("Selected place does not have valid coordinates");
            }
            announcement.setPlace(place);
            announcement.setAddress(null);
        } else if (dto.address() != null) {
            Address addr = findOrCreateAddressUseCase.execute(dto.address());
            announcement.setAddress(addr);
            announcement.setPlace(null);
        }

        if (dto.contactInfo() != null) {
            announcement.setContactInfo(new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails()));
        }
        if (dto.showAuthor() != null) announcement.setShowAuthor(dto.showAuthor());
        if (dto.listedOnProfile() != null) announcement.setListedOnProfile(dto.listedOnProfile());
        if (dto.photoUrls() != null) announcement.setPhotoUrls(dto.photoUrls());
        if (dto.neededFrom() != null) announcement.setNeededFrom(dto.neededFrom());
        if (dto.neededUntil() != null) announcement.setNeededUntil(dto.neededUntil());
        announcement.setUpdatedAt(Instant.now());

        Announcement saved = announcementRepository.save(announcement);
        eventPublisher.publishEvent(new AnnouncementSavedEvent(saved));
        return saved;
    }

    private Alias resolveAndValidateAlias(String aliasName, UUID accountId) {
        Alias alias = aliasRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("alias " + aliasName));

        switch (alias.getAliasType()) {
            case PERSON -> {
                Person person = personRepository.findByAccountId(accountId)
                        .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
                if (!person.getAliasName().equals(aliasName)) {
                    throw new IllegalArgumentException("Cannot publish as another person's profile");
                }
            }
            case PLACE -> {
                Place place = placeRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + aliasName));
                if (!place.getPlaceOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this place");
                }
            }
            case EVENT -> {
                var event = eventRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("event " + aliasName));
                if (!event.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this event");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));
                if (!community.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this community");
                }
            }
        }
        return alias;
    }
}
