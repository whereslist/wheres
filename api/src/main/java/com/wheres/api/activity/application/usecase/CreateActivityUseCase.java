package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.activity.application.dto.CreateActivityRequestDTO;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.entity.ActivitySchedule;
import com.wheres.api.activity.domain.event.ActivitySavedEvent;
import com.wheres.api.activity.domain.model.ActivitySource;
import com.wheres.api.activity.domain.model.ActivityStatus;
import com.wheres.api.activity.domain.model.RecurrenceType;
import com.wheres.api.activity.domain.model.SkillLevel;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class CreateActivityUseCase {

    private final ActivityRepository activityRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final EventRepository eventRepository;
    private final CommunityRepository communityRepository;
    private final CategoryRepository categoryRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;

    public CreateActivityUseCase(
            ActivityRepository activityRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher,
            PlaceRepository placeRepository,
            PersonRepository personRepository,
            AliasRepository aliasRepository,
            EventRepository eventRepository,
            CommunityRepository communityRepository,
            CategoryRepository categoryRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase) {
        this.activityRepository = activityRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.placeRepository = placeRepository;
        this.personRepository = personRepository;
        this.aliasRepository = aliasRepository;
        this.eventRepository = eventRepository;
        this.communityRepository = communityRepository;
        this.categoryRepository = categoryRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
    }

    public Activity execute(CreateActivityRequestDTO dto) {
        if (dto == null) throw new IllegalArgumentException("Activity payload is required");

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Alias ownerAlias = resolveOwnerAlias(dto.ownerAliasName(), accountId);

        // ── Resolve location: place OR address ──
        Place place = null;
        if (dto.placeAliasName() != null && !dto.placeAliasName().isBlank()) {
            place = placeRepository.findByAliasName(dto.placeAliasName())
                    .orElseThrow(() -> new RecordNotFoundException("place " + dto.placeAliasName()));
            if (place.getEffectiveAddress() == null
                    || place.getEffectiveAddress().getLatitude() == null
                    || place.getEffectiveAddress().getLongitude() == null) {
                throw new IllegalArgumentException("Selected place does not have valid coordinates");
            }
        }

        Address address = null;
        if (place == null && dto.address() != null) {
            address = findOrCreateAddressUseCase.execute(dto.address());
        }

        if (place == null && address == null) {
            throw new IllegalArgumentException(
                    "Location is required: select a place or provide an address with coordinates");
        }

        Category category = null;
        if (dto.categoryId() != null) {
            category = categoryRepository.findById(dto.categoryId()).orElse(null);
        }

        String slug = generateSlug(dto.title(), UUID.randomUUID().toString().substring(0, 6));

        List<ActivitySchedule> schedules = dto.schedules() != null
                ? dto.schedules().stream().map(s -> ActivitySchedule.builder()
                    .dayOfWeek(s.dayOfWeek())
                    .startTime(s.startTime())
                    .endTime(s.endTime())
                    .recurrenceType(s.recurrenceType() != null ? s.recurrenceType() : RecurrenceType.WEEKLY)
                    .build())
                .toList()
                : List.of();

        Activity activity = Activity.builder()
                .id(null)
                .slug(slug)
                .ownerAccountId(accountId)
                .ownerAlias(ownerAlias)
                .title(dto.title())
                .description(dto.description())
                .place(place)
                .address(address)
                .category(category)
                .schedules(schedules)
                .free(dto.free())
                .price(dto.price())
                .currency(dto.currency())
                .skillLevel(SkillLevel.ALL)
                .capacity(dto.capacity())
                .status(ActivityStatus.ACTIVE)
                .source(ActivitySource.MANUAL)
                .tags(dto.tags())
                .photoUrls(List.of())
                .participantCount(0)
                .build();

        ZoneId tz = resolveTimezone(activity);
        activity.setNextOccurrence(activity.calculateNextOccurrence(tz));

        Activity saved = activityRepository.save(activity);
        eventPublisher.publishEvent(new ActivitySavedEvent(saved));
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
                    throw new IllegalArgumentException("Cannot create activity as another person");
                }
            }
            case PLACE -> {
                Place pl = placeRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + requestedAliasName));
                if (!pl.getPlaceOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to create activity as this place");
                }
            }
            case EVENT -> {
                var event = eventRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("event " + requestedAliasName));
                if (!event.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to create activity as this event");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + requestedAliasName));
                if (!community.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to create activity as this community");
                }
            }
        }
        return alias;
    }

    private ZoneId resolveTimezone(Activity activity) {
        try {
            var addr = activity.getEffectiveAddress();
            if (addr != null && addr.getStreet() != null
                    && addr.getStreet().getCity() != null
                    && addr.getStreet().getCity().getTimeZone() != null) {
                return ZoneId.of(addr.getStreet().getCity().getTimeZone().getTimeZone());
            }
        } catch (Exception ignored) {}
        return ZoneId.of("America/Sao_Paulo");
    }

    private String generateSlug(String title, String suffix) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) base = "activity";
        return base + "-" + suffix;
    }
}
