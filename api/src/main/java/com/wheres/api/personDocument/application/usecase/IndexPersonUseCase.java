package com.wheres.api.personDocument.application.usecase;

import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.personDocument.domain.repository.PersonDocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class IndexPersonUseCase {

    private static final Logger logger = LoggerFactory.getLogger(IndexPersonUseCase.class);

    private final PersonDocumentRepository personDocumentRepository;
    private final FollowRepository followRepository;

    public IndexPersonUseCase(PersonDocumentRepository personDocumentRepository, FollowRepository followRepository) {
        this.personDocumentRepository = personDocumentRepository;
        this.followRepository = followRepository;
    }

    public void execute(Person person) {
        Long followerCount = followRepository.countFollowers(TargetType.PERSON, person.getId());
        // followerId is account.id, not person.id
        Long followingCount = person.getAccountId() != null
                ? followRepository.countFollowing(person.getAccountId())
                : 0L;
        logger.info("Indexing person {} with followerCount={}, followingCount={}",
            person.getAlias().getAliasName(), followerCount, followingCount);
        personDocumentRepository.save(person, followerCount, followingCount);
    }
}
