package com.wheres.api.account.infrastructure.rest;

import com.wheres.api.account.application.dto.*;
import com.wheres.api.account.application.usecase.*;
import com.wheres.api.account.infrastructure.presenter.AccountPresenter;
import com.wheres.api.community.application.usecase.ListMyCommunitiesUseCase;
import com.wheres.api.event.application.usecase.FindEventsByOwnerUseCase;
import com.wheres.api.place.application.usecase.FindPlacesByOwnerUseCase;
import com.wheres.api.service.application.usecase.GetMyServicesUseCase;
import com.wheres.api.product.application.usecase.GetMyProductsUseCase;
import com.wheres.api.announcement.application.usecase.GetMyAnnouncementsUseCase;
import com.wheres.api.activity.application.usecase.GetMyActivitiesUseCase;
import com.wheres.api.serviceProvider.application.usecase.GetMyServiceProviderUseCase;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final UpdateAccountDetailsUseCase updateAccountDetailsUseCase;
    private final UpdateUsernameUseCase updateUsernameUseCase;
    private final UpdatePasswordUseCase updatePasswordUseCase;
    private final DeleteAccountUseCase deleteAccountUseCase;
    private final AccountPresenter accountPresenter;
    private final FindPlacesByOwnerUseCase findPlacesByOwnerUseCase;
    private final FindEventsByOwnerUseCase findEventsByOwnerUseCase;
    private final ListMyCommunitiesUseCase listMyCommunitiesUseCase;
    private final GetMyServiceProviderUseCase getMyServiceProviderUseCase;
    private final GetMyServicesUseCase getMyServicesUseCase;
    private final GetMyProductsUseCase getMyProductsUseCase;
    private final GetMyAnnouncementsUseCase getMyAnnouncementsUseCase;
    private final GetMyActivitiesUseCase getMyActivitiesUseCase;

    public AccountController(
            CreateAccountUseCase createAccountUseCase,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            UpdateAccountDetailsUseCase updateAccountDetailsUseCase,
            UpdateUsernameUseCase updateUsernameUseCase,
            UpdatePasswordUseCase updatePasswordUseCase,
            DeleteAccountUseCase deleteAccountUseCase,
            AccountPresenter accountPresenter,
            FindPlacesByOwnerUseCase findPlacesByOwnerUseCase,
            FindEventsByOwnerUseCase findEventsByOwnerUseCase,
            ListMyCommunitiesUseCase listMyCommunitiesUseCase,
            GetMyServiceProviderUseCase getMyServiceProviderUseCase,
            GetMyServicesUseCase getMyServicesUseCase,
            GetMyProductsUseCase getMyProductsUseCase,
            GetMyAnnouncementsUseCase getMyAnnouncementsUseCase,
            GetMyActivitiesUseCase getMyActivitiesUseCase) {
        this.createAccountUseCase = createAccountUseCase;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.updateAccountDetailsUseCase = updateAccountDetailsUseCase;
        this.updateUsernameUseCase = updateUsernameUseCase;
        this.updatePasswordUseCase = updatePasswordUseCase;
        this.deleteAccountUseCase = deleteAccountUseCase;
        this.accountPresenter = accountPresenter;
        this.findPlacesByOwnerUseCase = findPlacesByOwnerUseCase;
        this.findEventsByOwnerUseCase = findEventsByOwnerUseCase;
        this.listMyCommunitiesUseCase = listMyCommunitiesUseCase;
        this.getMyServiceProviderUseCase = getMyServiceProviderUseCase;
        this.getMyServicesUseCase = getMyServicesUseCase;
        this.getMyProductsUseCase = getMyProductsUseCase;
        this.getMyAnnouncementsUseCase = getMyAnnouncementsUseCase;
        this.getMyActivitiesUseCase = getMyActivitiesUseCase;
    }

    @PostMapping("/public/accounts")
    public ResponseEntity<Void> create(@RequestBody @Valid NewAccountDTO dto) {
        createAccountUseCase.execute(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/auth/accounts/me")
    public ResponseEntity<AccountDTO> getAccount() {
        var account = getCurrentAccountUseCase.execute();
        var dto = accountPresenter.toAccountDTO(account);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/auth/accounts/me/owner-options")
    public ResponseEntity<OwnerProfileOptionsResponseDTO> getOwnerOptions() {
        var account = getCurrentAccountUseCase.execute();

        var places = findPlacesByOwnerUseCase.execute(account.getId());
        var events = findEventsByOwnerUseCase.execute(account.getId());
        var communities = listMyCommunitiesUseCase.execute();
        var serviceProvider = getMyServiceProviderUseCase.execute();

        var response = accountPresenter.toOwnerProfileOptionsResponseDTO(
                account,
                places,
                events,
                communities,
                serviceProvider
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/auth/accounts/me/linkable-entities")
    public ResponseEntity<OwnerLinkableEntitiesResponseDTO> getLinkableEntities(
            @RequestParam(defaultValue = "200") int size
    ) {
        int safeSize = Math.max(1, Math.min(size, 500));

        var services = getMyServicesUseCase.execute(0, safeSize).getContent();
        var products = getMyProductsUseCase.execute(0, safeSize).getContent();
        var announcements = getMyAnnouncementsUseCase.execute(0, safeSize).getContent();
        var activities = getMyActivitiesUseCase.execute(PageRequest.of(0, safeSize)).getContent();

        var response = accountPresenter.toOwnerLinkableEntitiesResponseDTO(
                services,
                products,
                announcements,
                activities
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/auth/accounts/me/details")
    public ResponseEntity<Void> patchAccountDetails(@RequestBody @Valid UpdateAccountDetailsDTO dto) {
        updateAccountDetailsUseCase.execute(dto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/accounts/me/username")
    public ResponseEntity<Void> patchUsername(@RequestBody @Valid NewUsernameDTO dto) {
        updateUsernameUseCase.execute(dto.username());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/accounts/me/password")
    public ResponseEntity<Void> patchPassword(@RequestBody @Valid NewPasswordDTO dto) {
        updatePasswordUseCase.execute(dto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/auth/accounts/me")
    public ResponseEntity<Void> deleteAccount() {
        deleteAccountUseCase.execute();
        return ResponseEntity.noContent().build();
    }
}