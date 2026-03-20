package com.wheres.api.activity.infrastructure.persistence;

import com.wheres.api.activity.domain.entity.ActivityParticipant;
import com.wheres.api.activity.domain.repository.ActivityParticipantRepository;
import com.wheres.api.activity.infrastructure.mapper.ActivityMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaActivityParticipantRepository implements ActivityParticipantRepository {

    private final SpringDataActivityParticipantRepository springData;
    private final ActivityMapper mapper;

    public JpaActivityParticipantRepository(SpringDataActivityParticipantRepository springData, ActivityMapper mapper) {
        this.springData = springData;
        this.mapper = mapper;
    }

    @Override
    public ActivityParticipant save(ActivityParticipant participant) {
        ActivityParticipantEntity entity = mapper.toParticipantEntity(participant);
        return mapper.toParticipantDomain(springData.save(entity));
    }

    @Override
    public Optional<ActivityParticipant> findByActivityIdAndAccountId(UUID activityId, UUID accountId) {
        return springData.findByActivityIdAndAccountId(activityId, accountId)
                .map(mapper::toParticipantDomain);
    }

    @Override
    public void delete(ActivityParticipant participant) {
        springData.findByActivityIdAndAccountId(participant.getActivityId(), participant.getAccountId())
                .ifPresent(springData::delete);
    }

    @Override
    public int countByActivityId(UUID activityId) {
        return springData.countByActivityId(activityId);
    }
}
