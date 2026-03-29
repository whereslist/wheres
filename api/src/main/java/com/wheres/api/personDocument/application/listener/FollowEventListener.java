package com.wheres.api.personDocument.application.listener;

import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.eventDocument.application.usecase.IndexEventUseCase;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.event.FollowCreatedEvent;
import com.wheres.api.follow.domain.event.FollowRemovedEvent;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.personDocument.application.usecase.IndexPersonUseCase;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.placeDocument.application.usecase.IndexPlaceUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

@Component
public class FollowEventListener {

    private static final Logger logger = LoggerFactory.getLogger(FollowEventListener.class);

    private final IndexPersonUseCase indexPersonUseCase;
    private final IndexPlaceUseCase indexPlaceUseCase;
    private final IndexEventUseCase indexEventUseCase;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;

    public FollowEventListener(IndexPersonUseCase indexPersonUseCase,
                               IndexPlaceUseCase indexPlaceUseCase,
                               IndexEventUseCase indexEventUseCase,
                               PersonRepository personRepository,
                               PlaceRepository placeRepository,
                               EventRepository eventRepository) {
        this.indexPersonUseCase = indexPersonUseCase;
        this.indexPlaceUseCase = indexPlaceUseCase;
        this.indexEventUseCase = indexEventUseCase;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener
    public void handleFollowCreatedEvent(FollowCreatedEvent event) {
        try {
            logger.info("FollowCreatedEvent received: followerId={}, targetType={}, targetId={}",
                event.followerId(), event.targetType(), event.targetId());
            // Reindex target (update followerCount)
            reindexTarget(event.targetType(), event.targetId());
            // Reindex follower (update followingCount)
            reindexPersonById(event.followerId());
        } catch (Exception e) {
            logger.error("Failed to handle FollowCreatedEvent: {}", e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener
    public void handleFollowRemovedEvent(FollowRemovedEvent event) {
        try {
            logger.info("FollowRemovedEvent received: followerId={}, targetType={}, targetId={}",
                event.followerId(), event.targetType(), event.targetId());
            // Reindex target (update followerCount)
            reindexTarget(event.targetType(), event.targetId());
            // Reindex follower (update followingCount)
            reindexPersonById(event.followerId());
        } catch (Exception e) {
            logger.error("Failed to handle FollowRemovedEvent: {}", e.getMessage());
        }
    }

    private void reindexTarget(TargetType targetType, UUID targetId) {
        switch (targetType) {
            case PERSON -> reindexPersonById(targetId);
            case PLACE -> reindexPlaceById(targetId);
            case EVENT -> reindexEventById(targetId);
            case SERVICE_PROVIDER, COMMUNITY -> { }
        }
    }

    private void reindexPersonById(UUID personId) {
        logger.info("Reindexing person: {}", personId);
        personRepository.findById(personId).ifPresent(person -> {
            logger.info("Found person to reindex: {}", person.getAlias().getAliasName());
            indexPersonUseCase.execute(person);
        });
    }

    private void reindexPlaceById(UUID placeId) {
        logger.info("Reindexing place: {}", placeId);
        placeRepository.findById(placeId).ifPresent(place -> {
            logger.info("Found place to reindex: {}", place.getAlias().getAliasName());
            indexPlaceUseCase.execute(place);
        });
    }

    private void reindexEventById(UUID eventId) {
        logger.info("Reindexing event: {}", eventId);
        eventRepository.findById(eventId).ifPresent(event -> {
            logger.info("Found event to reindex: {}", event.getAlias().getAliasName());
            indexEventUseCase.execute(event);
        });
    }
}
