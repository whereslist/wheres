package com.wheres.api.personDocument.application.listener;

import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.event.FollowCreatedEvent;
import com.wheres.api.follow.domain.event.FollowRemovedEvent;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.personDocument.application.usecase.IndexPersonUseCase;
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
    private final PersonRepository personRepository;

    public FollowEventListener(IndexPersonUseCase indexPersonUseCase, PersonRepository personRepository) {
        this.indexPersonUseCase = indexPersonUseCase;
        this.personRepository = personRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener
    public void handleFollowCreatedEvent(FollowCreatedEvent event) {
        logger.info("FollowCreatedEvent received: followerId={}, targetType={}, targetId={}",
            event.followerId(), event.targetType(), event.targetId());
        // Reindex target (update followerCount)
        reindexPersonIfApplicable(event.targetType(), event.targetId());
        // Reindex follower (update followingCount)
        reindexPersonById(event.followerId());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener
    public void handleFollowRemovedEvent(FollowRemovedEvent event) {
        logger.info("FollowRemovedEvent received: followerId={}, targetType={}, targetId={}",
            event.followerId(), event.targetType(), event.targetId());
        // Reindex target (update followerCount)
        reindexPersonIfApplicable(event.targetType(), event.targetId());
        // Reindex follower (update followingCount)
        reindexPersonById(event.followerId());
    }

    private void reindexPersonIfApplicable(TargetType targetType, UUID targetId) {
        if (targetType == TargetType.PERSON) {
            reindexPersonById(targetId);
        }
    }

    private void reindexPersonById(UUID personId) {
        logger.info("Reindexing person: {}", personId);
        personRepository.findById(personId).ifPresent(person -> {
            logger.info("Found person to reindex: {}", person.getAlias().getAliasName());
            indexPersonUseCase.execute(person);
        });
    }
}
