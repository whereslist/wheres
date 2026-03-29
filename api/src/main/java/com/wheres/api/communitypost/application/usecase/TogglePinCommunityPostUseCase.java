package com.wheres.api.communitypost.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TogglePinCommunityPostUseCase {

    private final CommunityPostRepository postRepository;
    private final CommunityRepository communityRepository;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;

    public TogglePinCommunityPostUseCase(
            CommunityPostRepository postRepository,
            CommunityRepository communityRepository,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway) {
        this.postRepository = postRepository;
        this.communityRepository = communityRepository;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public boolean execute(String postSlug) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        CommunityPost post = postRepository.findBySlug(postSlug)
                .orElseThrow(() -> new RecordNotFoundException("post " + postSlug));

        var community = communityRepository.findById(post.getCommunityId())
                .orElseThrow(() -> new RecordNotFoundException("community"));

        communityAccessService.requireRequestManager(community, accountId);

        post.setPinned(!post.isPinned());
        postRepository.save(post);

        return post.isPinned();
    }
}
