package com.wheres.api.channel.application.usecase;

import com.wheres.api.channel.application.dto.ChannelResponseDTO;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.topic.domain.repository.TopicRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListChannelsUseCase {

    private final ChannelRepository channelRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final TopicRepository topicRepository;

    public ListChannelsUseCase(
            ChannelRepository channelRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            TopicRepository topicRepository) {
        this.channelRepository = channelRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.topicRepository = topicRepository;
    }

    public List<ChannelResponseDTO> execute(String communityAliasName) {
        Community community = communityRepository.findByAliasName(communityAliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + communityAliasName));

        communityAccessService.assertCanViewContent(community);

        List<Channel> channels = channelRepository.findByCommunityIdOrderByPosition(community.getId());

        return channels.stream().map(ch -> new ChannelResponseDTO(
                ch.getSlug(),
                ch.getName(),
                ch.getDescription(),
                ch.getPosition(),
                ch.isDefault(),
                topicRepository.countByChannelId(ch.getId()),
                ch.getCreatedAt()
        )).toList();
    }
}
