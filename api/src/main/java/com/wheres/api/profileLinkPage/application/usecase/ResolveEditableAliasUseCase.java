package com.wheres.api.profileLinkPage.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ResolveEditableAliasUseCase {

    private final AliasRepository aliasRepository;
    private final AccountGateway accountGateway;
    private final ServiceProviderRepository serviceProviderRepository;

    public ResolveEditableAliasUseCase(AliasRepository aliasRepository,
                                       AccountGateway accountGateway,
                                       ServiceProviderRepository serviceProviderRepository) {
        this.aliasRepository = aliasRepository;
        this.accountGateway = accountGateway;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    public Alias execute(String aliasName) {
        Alias alias = aliasRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        Account account = accountGateway.getSessionAccount()
                .orElseThrow(AccessForbiddenException::new);

        if (alias.getAliasType() == AliasType.PERSON) {
            String currentPersonAlias = account.getPerson() != null ? account.getPerson().getAliasName() : null;
            if (currentPersonAlias != null && currentPersonAlias.equals(aliasName)) {
                return alias;
            }
            throw new AccessForbiddenException();
        }

        if (alias.getAliasType() == AliasType.SERVICE_PROVIDER) {
            boolean ownsProfile = serviceProviderRepository.findByAliasName(aliasName)
                    .map(sp -> sp.getOwnerAccountId() != null && sp.getOwnerAccountId().equals(account.getId()))
                    .orElse(false);
            if (ownsProfile) {
                return alias;
            }
            throw new AccessForbiddenException();
        }

        throw new AccessForbiddenException();
    }
}
