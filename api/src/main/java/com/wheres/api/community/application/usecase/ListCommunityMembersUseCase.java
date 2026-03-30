package com.wheres.api.community.application.usecase;

import com.wheres.api.community.application.dto.CommunityMemberDTO;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ListCommunityMembersUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityAccessService communityAccessService;
    private final PersonRepository personRepository;
    private final StorageGateway storageGateway;

    public ListCommunityMembersUseCase(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            CommunityAccessService communityAccessService,
            PersonRepository personRepository,
            StorageGateway storageGateway) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.communityAccessService = communityAccessService;
        this.personRepository = personRepository;
        this.storageGateway = storageGateway;
    }

    public List<CommunityMemberDTO> execute(String aliasName) {
        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        communityAccessService.assertCanViewContent(community);

        var members = communityMemberRepository.findByCommunityIdAndStatusOrderByCreatedAtAsc(
                community.getId(), CommunityMemberStatus.ACTIVE);

        var accountIds = members.stream()
                .map(m -> m.getAccountId())
                .collect(Collectors.toSet());

        Map<UUID, Person> personMap = personRepository.findAllByAccountIdIn(accountIds)
                .stream()
                .collect(Collectors.toMap(Person::getAccountId, Function.identity()));

        return members.stream()
                .map(member -> toDTO(member, personMap.get(member.getAccountId())))
                .toList();
    }

    public Page<CommunityMemberDTO> execute(String aliasName, Pageable pageable) {
        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        communityAccessService.assertCanViewContent(community);

        var membersPage = communityMemberRepository.findByCommunityIdAndStatus(
                community.getId(), CommunityMemberStatus.ACTIVE, pageable);

        var accountIds = membersPage.getContent().stream()
                .map(m -> m.getAccountId())
                .collect(Collectors.toSet());

        Map<UUID, Person> personMap = personRepository.findAllByAccountIdIn(accountIds)
                .stream()
                .collect(Collectors.toMap(Person::getAccountId, Function.identity()));

        return membersPage.map(member -> toDTO(member, personMap.get(member.getAccountId())));
    }

    private CommunityMemberDTO toDTO(com.wheres.api.community.domain.entity.CommunityMember member, Person person) {
        String photoUrl = person != null ? person.getPhotoUrl() : null;
        if (photoUrl != null && !photoUrl.isBlank()
                && !photoUrl.startsWith("http://") && !photoUrl.startsWith("https://")) {
            photoUrl = storageGateway.generateTemporaryAccessUrl(photoUrl, Duration.ofMinutes(5));
        }
        return new CommunityMemberDTO(
                member.getId(),
                person != null ? person.getAliasName() : null,
                person != null ? person.getName() : "Wheres user",
                photoUrl,
                member.getRole(),
                member.getStatus(),
                member.getCreatedAt()
        );
    }
}
