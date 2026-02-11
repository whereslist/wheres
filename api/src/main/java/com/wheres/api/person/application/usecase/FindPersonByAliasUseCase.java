package com.wheres.api.person.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.person.application.dto.PersonOutput;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.application.dto.PlaceOutput;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class FindPersonByAliasUseCase {
    private final PersonRepository personRepository;
    private final FollowRepository followRepository;
        private final FavoriteRepository favoriteRepository;
    private final AccountGateway accountGateway;

    public FindPersonByAliasUseCase(PersonRepository personRepository,
                                    FollowRepository followRepository,
                                                                        AccountGateway accountGateway,
                                                                        FavoriteRepository favoriteRepository) {
        this.personRepository = personRepository;
        this.followRepository = followRepository;
                this.favoriteRepository = favoriteRepository;
        this.accountGateway = accountGateway;
    }

    public PersonOutput execute(String aliasName) {
        Person person = personRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        boolean isFollowing = accountGateway.getSessionAccount()
                .map(account -> followRepository.findByFollowerAndTarget(
                        account.getId(),
                        TargetType.PERSON,
                        person.getId()
                ).isPresent())
                .orElse(false);

        boolean isFavorite = accountGateway.getSessionAccount()
                .map(account -> favoriteRepository.findByFollowerAndTarget(
                        account.getId(),
                        TargetType.PERSON,
                        person.getId()
                ).isPresent())
                .orElse(false);

        return new PersonOutput(person, isFollowing, isFavorite);
    }
}