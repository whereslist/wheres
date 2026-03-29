package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.dto.CommunityMemberSummaryDTO;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
public class ListPendingCommunityRequestsUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;
    private final PersonRepository personRepository;
    private final StorageGateway storageGateway;

    public ListPendingCommunityRequestsUseCase(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway,
            PersonRepository personRepository,
            StorageGateway storageGateway) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
        this.personRepository = personRepository;
        this.storageGateway = storageGateway;
    }

    public List<CommunityMemberSummaryDTO> execute(String aliasName) {
        var community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        var account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"));

        communityAccessService.requireRequestManager(community, account.getId());

        return communityMemberRepository.findByCommunityIdAndStatusOrderByCreatedAtAsc(
                        community.getId(), CommunityMemberStatus.PENDING)
                .stream()
                .map(member -> {
                    var person = personRepository.findByAccountId(member.getAccountId()).orElse(null);
                    String photoUrl = person != null ? person.getPhotoUrl() : null;
                    if (photoUrl != null && !photoUrl.isBlank()
                            && !photoUrl.startsWith("http://") && !photoUrl.startsWith("https://")) {
                        photoUrl = storageGateway.generateTemporaryAccessUrl(photoUrl, Duration.ofMinutes(5));
                    }
                    return new CommunityMemberSummaryDTO(
                            member.getId(),
                            person != null ? person.getAliasName() : null,
                            person != null ? person.getName() : "Wheres user",
                            photoUrl,
                            member.getCreatedAt()
                    );
                })
                .toList();
    }
}
