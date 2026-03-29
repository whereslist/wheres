package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.dto.CreateCommunityRequestDTO;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.shared.feature.domain.entity.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.UUID;

@Service
public class CreateCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final ChannelRepository channelRepository;
    private final AccountGateway accountGateway;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;

    public CreateCommunityUseCase(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            ChannelRepository channelRepository,
            AccountGateway accountGateway,
            ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.channelRepository = channelRepository;
        this.accountGateway = accountGateway;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
    }

    @Transactional
    public Community execute(CreateCommunityRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Community payload is required");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        validateAliasUniquenessUseCase.execute(dto.aliasName());

        Community community = Community.builder()
                .id(UUID.randomUUID())
                .ownerAccountId(accountId)
                .profile(new Profile(dto.name(), dto.description(), null))
                .alias(new Alias(UUID.randomUUID(), dto.aliasName(), AliasType.COMMUNITY))
                .about(dto.about())
                .guidelines(dto.guidelines())
                .locationHint(dto.locationHint())
                .visibility(dto.visibility())
                .tags(dto.tags() != null ? new ArrayList<>(dto.tags()) : new ArrayList<>())
                .build();

        Community savedCommunity = communityRepository.save(community);

        communityMemberRepository.save(CommunityMember.builder()
                .communityId(savedCommunity.getId())
                .accountId(accountId)
                .role(CommunityRole.OWNER)
                .status(CommunityMemberStatus.ACTIVE)
                .build());

        channelRepository.save(Channel.builder()
                .slug(dto.aliasName() + "-geral")
                .communityId(savedCommunity.getId())
                .name("Geral")
                .description("Canal geral da community")
                .position(0)
                .isDefault(true)
                .build());

        return savedCommunity;
    }
}
