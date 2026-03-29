package com.wheres.api.communitypost.application.usecase;

import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ListCommunityPostsUseCase {

    private final CommunityPostRepository communityPostRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;

    public ListCommunityPostsUseCase(
            CommunityPostRepository communityPostRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService) {
        this.communityPostRepository = communityPostRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
    }

    public Page<CommunityPost> execute(String aliasName, int page, int size) {
        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        communityAccessService.assertCanViewContent(community);

        return communityPostRepository.findByCommunityId(
                community.getId(),
                PageRequest.of(page, size)
        );
    }
}
