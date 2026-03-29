package com.wheres.api.channel.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.channel.application.dto.UpdateChannelRequestDTO;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateChannelUseCase {

    private final ChannelRepository channelRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public UpdateChannelUseCase(
            ChannelRepository channelRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway) {
        this.channelRepository = channelRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public Channel execute(String communityAliasName, String channelSlug, UpdateChannelRequestDTO dto) {
        Community community = communityRepository.findByAliasName(communityAliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + communityAliasName));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireRequestManager(community, accountId);

        Channel channel = channelRepository.findBySlug(channelSlug)
                .orElseThrow(() -> new RecordNotFoundException("channel " + channelSlug));

        if (dto.name() != null) channel.setName(dto.name().trim());
        if (dto.description() != null) channel.setDescription(dto.description().trim());

        return channelRepository.save(channel);
    }
}
