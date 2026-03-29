package com.wheres.api.channel.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteChannelUseCase {

    private final ChannelRepository channelRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public DeleteChannelUseCase(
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
    public void execute(String communityAliasName, String channelSlug) {
        Community community = communityRepository.findByAliasName(communityAliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + communityAliasName));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireRequestManager(community, accountId);

        Channel channel = channelRepository.findBySlug(channelSlug)
                .orElseThrow(() -> new RecordNotFoundException("channel " + channelSlug));

        if (channel.isDefault()) {
            throw new AccessForbiddenException();
        }

        channelRepository.deleteById(channel.getId());
    }
}
