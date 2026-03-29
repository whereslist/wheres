package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.dto.CommunitySummaryDTO;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.community.infrastructure.presenter.CommunityPresenter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ListMyCommunitiesUseCase {

    private final CommunityRepository communityRepository;
    private final AccountGateway accountGateway;
    private final CommunityPresenter communityPresenter;

    public ListMyCommunitiesUseCase(
            CommunityRepository communityRepository,
            AccountGateway accountGateway,
            CommunityPresenter communityPresenter) {
        this.communityRepository = communityRepository;
        this.accountGateway = accountGateway;
        this.communityPresenter = communityPresenter;
    }

    public List<CommunitySummaryDTO> execute() {
        var account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"));
        return communityPresenter.toSummaryDTO(communityRepository.findByOwnerAccountId(account.getId()));
    }
}
