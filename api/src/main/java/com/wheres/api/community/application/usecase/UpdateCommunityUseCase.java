package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.community.application.dto.UpdateCommunityRequestDTO;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Objects;

@Service
public class UpdateCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final AccountGateway accountGateway;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;

    public UpdateCommunityUseCase(
            CommunityRepository communityRepository,
            AccountGateway accountGateway,
            ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase) {
        this.communityRepository = communityRepository;
        this.accountGateway = accountGateway;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
    }

    @Transactional
    public Community execute(String aliasName, UpdateCommunityRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Community payload is required");
        }

        var account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"));

        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        if (!Objects.equals(community.getOwnerAccountId(), account.getId())) {
            throw new AccessForbiddenException();
        }

        if (dto.aliasName() != null && !dto.aliasName().isBlank() && !dto.aliasName().equals(community.getAliasName())) {
            validateAliasUniquenessUseCase.execute(dto.aliasName());
            community.setAliasName(dto.aliasName());
        }
        if (dto.name() != null) {
            community.setName(dto.name());
        }
        if (dto.description() != null) {
            community.setDescription(dto.description());
        }
        if (dto.about() != null) {
            community.setAbout(dto.about());
        }
        if (dto.guidelines() != null) {
            community.setGuidelines(dto.guidelines());
        }
        if (dto.locationHint() != null) {
            community.setLocationHint(dto.locationHint());
        }
        if (dto.visibility() != null) {
            community.setVisibility(dto.visibility());
        }
        if (dto.tags() != null) {
            community.setTags(new ArrayList<>(dto.tags()));
        }

        return communityRepository.save(community);
    }
}
