package com.wheres.api.authentication.application.listener;

import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AccountEventListener {

    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;

    public AccountEventListener(RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase) {
        this.refreshUserDetailsInAllSessionsUseCase = refreshUserDetailsInAllSessionsUseCase;
    }

    @EventListener
    public void handlePersonSavedEvent(AccountUpdatedEvent event) {
        refreshUserDetailsInAllSessionsUseCase.execute(event.account().getUsername());
    }
}
