package com.wheres.api.channel.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.channel.application.dto.CreateChannelRequestDTO;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CreateChannelUseCase {

    private final ChannelRepository channelRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public CreateChannelUseCase(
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
    public Channel execute(String communityAliasName, CreateChannelRequestDTO dto) {
        Community community = communityRepository.findByAliasName(communityAliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + communityAliasName));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        communityAccessService.requireRequestManager(community, accountId);

        List<Channel> existing = channelRepository.findByCommunityIdOrderByPosition(community.getId());
        int nextPosition = existing.stream().mapToInt(Channel::getPosition).max().orElse(-1) + 1;

        Channel channel = Channel.builder()
                .slug(generateSlug(dto.name(), UUID.randomUUID().toString().substring(0, 6)))
                .communityId(community.getId())
                .name(dto.name().trim())
                .description(dto.description() != null ? dto.description().trim() : null)
                .position(nextPosition)
                .isDefault(false)
                .build();

        return channelRepository.save(channel);
    }

    private String generateSlug(String name, String suffix) {
        String base = name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) base = "channel";
        return base + "-" + suffix;
    }
}
