package com.wheres.api.announcement.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.announcement.application.dto.CreateAnnouncementRequestDTO;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.event.AnnouncementSavedEvent;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateAnnouncementUseCase {

    private final AnnouncementRepository announcementRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final EventRepository eventRepository;
    private final CommunityRepository communityRepository;

    public CreateAnnouncementUseCase(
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

    public Announcement execute(CreateAnnouncementRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Announcement payload is required");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Alias ownerAlias = resolveOwnerAlias(dto.ownerAliasName(), accountId);

        UUID announcementId = UUID.randomUUID();
        String slug = generateSlug(dto.title(), announcementId.toString().substring(0, 6));

        boolean placeReferenceProvided = dto.placeId() != null
                || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank());

        Place place = null;
        if (dto.placeId() != null) {
            place = placeRepository.findById(dto.placeId()).orElse(null);
        } else if (dto.placeAliasName() != null && !dto.placeAliasName().isBlank()) {
            place = placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
        }
        if (placeReferenceProvided && place == null) {
            throw new IllegalArgumentException("Selected place was not found");
        }

        Address address = null;
        if (place == null && dto.address() != null) {
            address = findOrCreateAddressUseCase.execute(dto.address());
        }
        if (place == null && address == null) {
            throw new IllegalArgumentException("Location is required: select a place or provide an address with coordinates");
        }
        if (place != null && (place.getEffectiveAddress() == null
                || place.getEffectiveAddress().getLatitude() == null
                || place.getEffectiveAddress().getLongitude() == null)) {
            throw new IllegalArgumentException("Selected place does not have valid coordinates");
        }

        Announcement announcement = new Announcement(
                announcementId,
                slug,
                accountId,
                ownerAlias,
                dto.title(),
                dto.description(),
                dto.announcementType() != null ? dto.announcementType() : AnnouncementType.NEIGHBORHOOD,
                null,
                place,
                address,
                dto.contactInfo() != null
                        ? new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails())
                        : new ContactInfo(),
                dto.showAuthor(),
                dto.listedOnProfile(),
                dto.photoUrls(),
                null,
                null,
                null,
                0L,
                dto.neededFrom(),
                dto.neededUntil()
        );

        Announcement saved = announcementRepository.save(announcement);
        eventPublisher.publishEvent(new AnnouncementSavedEvent(saved));
        return saved;
    }

    private Alias resolveOwnerAlias(String requestedAliasName, UUID accountId) {
        if (requestedAliasName == null || requestedAliasName.isBlank()) {
            return personRepository.findByAccountId(accountId)
                    .map(Person::getAlias)
                    .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
        }

        Alias alias = aliasRepository.findByAliasName(requestedAliasName)
                .orElseThrow(() -> new RecordNotFoundException("alias " + requestedAliasName));

        switch (alias.getAliasType()) {
            case PERSON -> {
                Person person = personRepository.findByAccountId(accountId)
                        .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
                if (!person.getAliasName().equals(requestedAliasName)) {
                    throw new IllegalArgumentException("Cannot publish as another person's profile");
                }
            }
            case PLACE -> {
                Place place = placeRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + requestedAliasName));
                if (!place.getPlaceOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this place");
                }
            }
            case EVENT -> {
                var event = eventRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("event " + requestedAliasName));
                if (!event.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this event");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + requestedAliasName));
                if (!community.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this community");
                }
            }
        }
        return alias;
    }

    private String generateSlug(String title, String suffix) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) base = "announcement";
        return base + "-" + suffix;
    }
}
