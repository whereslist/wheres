package com.wheres.api.follow.application.usecase;

import com.wheres.api.follow.application.dto.FollowingDTO;
import com.wheres.api.follow.application.dto.FollowingOutput;
import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
public class ListFollowingUseCase {
    private final FollowRepository followRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;

    public ListFollowingUseCase(FollowRepository followRepository,
                                PersonRepository personRepository,
                                PlaceRepository placeRepository) {
        this.followRepository = followRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
    }

    public List<FollowingOutput> execute(UUID followerId, int page, int size) {
        List<Follow> follows = followRepository.findByFollower(followerId, page, size);

        return follows.stream().map(follow -> switch (follow.getTargetType()) {
            case PERSON -> personRepository.findById(follow.getTargetId())
                    .map(p -> new FollowingOutput(p.getAliasName(), p.getName(), p.getPhotoUrl(), TargetType.PERSON, p))
                    .orElse(null);
            case PLACE -> placeRepository.findById(follow.getTargetId())
                    .map(p -> new FollowingOutput(p.getAliasName(), p.getName(), p.getPhotoUrl(), TargetType.PLACE, p))
                    .orElse(null);
            case EVENT -> null;
        }).filter(Objects::nonNull).toList();
    }
}