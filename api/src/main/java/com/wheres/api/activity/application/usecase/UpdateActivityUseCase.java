package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.activity.application.dto.UpdateActivityRequestDTO;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.entity.ActivitySchedule;
import com.wheres.api.activity.domain.event.ActivitySavedEvent;
import com.wheres.api.activity.domain.model.RecurrenceType;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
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

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class UpdateActivityUseCase {

    private final ActivityRepository activityRepository;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final EventRepository eventRepository;
    private final CommunityRepository communityRepository;
    private final PlaceRepository placeRepository;
    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;

    public UpdateActivityUseCase(ActivityRepository activityRepository, AccountGateway accountGateway,
                                 PersonRepository personRepository, AliasRepository aliasRepository,
                                 EventRepository eventRepository, CommunityRepository communityRepository,
                                 PlaceRepository placeRepository, CategoryRepository categoryRepository,
                                 ApplicationEventPublisher eventPublisher,
                                 FindOrCreateAddressUseCase findOrCreateAddressUseCase) {
        this.activityRepository = activityRepository;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
        this.aliasRepository = aliasRepository;
        this.eventRepository = eventRepository;
        this.communityRepository = communityRepository;
        this.placeRepository = placeRepository;
        this.categoryRepository = categoryRepository;
        this.eventPublisher = eventPublisher;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
    }

    public Activity execute(String slug, UpdateActivityRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Activity activity = activityRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("activity " + slug));

        if (!activity.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to update this activity");
        }

        if (dto.title() != null) activity.setTitle(dto.title());
        if (dto.description() != null) activity.setDescription(dto.description());
        if (dto.free() != null) activity.setFree(dto.free());
        if (dto.price() != null) activity.setPrice(dto.price());
        if (dto.currency() != null) activity.setCurrency(dto.currency());
        if (dto.skillLevel() != null) activity.setSkillLevel(dto.skillLevel());
        if (dto.capacity() != null) activity.setCapacity(dto.capacity());
        if (dto.status() != null) activity.setStatus(dto.status());
        if (dto.tags() != null) activity.setTags(dto.tags());

        if (dto.ownerAliasName() != null) {
            Alias newAlias = dto.ownerAliasName().isBlank()
                ? personRepository.findByAccountId(accountId)
                    .map(Person::getAlias)
                    .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId))
                : resolveAndValidateAlias(dto.ownerAliasName(), accountId);
            activity.setOwnerAlias(newAlias);
        }

        // ── Update location: place OR address ──
        if (dto.placeAliasName() != null) {
            Place place = placeRepository.findByAliasName(dto.placeAliasName())
                    .orElseThrow(() -> new RecordNotFoundException("place " + dto.placeAliasName()));
            activity.setPlace(place);
            activity.setAddress(null); // place takes precedence
        } else if (dto.address() != null) {
            Address address = findOrCreateAddressUseCase.execute(dto.address());
            activity.setAddress(address);
            activity.setPlace(null); // switching to address-only
        }

        if (dto.categoryId() != null) {
            activity.setCategory(categoryRepository.findById(dto.categoryId()).orElse(null));
        }

        if (dto.schedules() != null) {
            activity.setSchedules(dto.schedules().stream().map(s -> ActivitySchedule.builder()
                    .dayOfWeek(s.dayOfWeek())
                    .startTime(s.startTime())
                    .endTime(s.endTime())
                    .recurrenceType(s.recurrenceType() != null ? s.recurrenceType() : RecurrenceType.WEEKLY)
                    .build()).toList());
        }

        ZoneId tz = resolveTimezone(activity);
        activity.setNextOccurrence(activity.calculateNextOccurrence(tz));
        activity.setUpdatedAt(Instant.now());

        Activity saved = activityRepository.save(activity);
        eventPublisher.publishEvent(new ActivitySavedEvent(saved));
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

    private ZoneId resolveTimezone(Activity activity) {
        try {
            var addr = activity.getEffectiveAddress();
            if (addr != null && addr.getStreet() != null
                    && addr.getStreet().getCity() != null
                    && addr.getStreet().getCity().getTimeZone() != null) {
                return ZoneId.of(addr.getStreet().getCity().getTimeZone().getTimeZone());
            }
        } catch (Exception ignored) {}
        return ZoneId.systemDefault();
    }
}
