package com.wheres.api.account.infrastructure.presenter;

import com.wheres.api.account.application.dto.AccountDTO;
import com.wheres.api.account.application.dto.OwnerLinkableEntitiesResponseDTO;
import com.wheres.api.account.application.dto.OwnerLinkableEntityOptionDTO;
import com.wheres.api.account.application.dto.OwnerProfileOptionDTO;
import com.wheres.api.account.application.dto.OwnerProfileOptionsResponseDTO;
import com.wheres.api.account.application.dto.UserDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.accountPreference.application.dto.AccountPreferenceDTO;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailDTO;
import com.wheres.api.community.application.dto.CommunitySummaryDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.language.application.dto.LanguageDTO;
import com.wheres.api.nationality.application.dto.NationalityDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.serviceProvider.application.dto.ServiceProviderResponseDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AccountPresenter {

    private final StorageGateway storageGateway;

    public AccountPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public AccountDTO toAccountDTO(Account account) {
        if (account == null) {
            return null;
        }
        Locale currentUserLocale = LocaleContextHolder.getLocale();
        var nationalityDTO = new NationalityDTO(
                account.getNationalityId(),
                account.getNationalityName(currentUserLocale)
        );
        var accountSecurityDetailDTO = new AccountSecurityDetailDTO(
                account.getDateOfBirth(),
                account.getGender(),
                nationalityDTO
        );
        var languageDTO = new LanguageDTO(
                account.getLanguageCode(),
                account.getLanguageName()
        );
        var accountPreferenceDTO = new AccountPreferenceDTO(
                languageDTO
        );
        return new AccountDTO(
                account.getUsername(),
                account.getFirstName(),
                account.getLastName(),
                accountSecurityDetailDTO,
                accountPreferenceDTO,
                account.isEnabled()
        );
    }

    public UserDTO toUserDTO(Account account) {
        if (account == null) {
            return null;
        }
        var person = account.getPerson();
        var name = person != null ? person.getName() : null;

        String photoUrl = person != null ? person.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;

        var aliasName = person != null && person.getAlias() != null ? person.getAlias().getAliasName() : null;
        Set<String> roleNames = account.getRoles().stream().map(Role::getValue).collect(Collectors.toSet());

        var languageDTO = new LanguageDTO(
                account.getLanguageCode(),
                account.getLanguageName()
        );

        var accountPreferenceDTO = new AccountPreferenceDTO(
                languageDTO
        );

        return new UserDTO(
                name,
                securePhotoUrl,
                aliasName,
                roleNames,
                accountPreferenceDTO
        );
    }

    public OwnerProfileOptionsResponseDTO toOwnerProfileOptionsResponseDTO(
            Account account,
            List<Place> places,
            List<Event> events,
            List<CommunitySummaryDTO> communities,
            Optional<ServiceProviderResponseDTO> serviceProvider
    ) {
        OwnerProfileOptionDTO person = null;
        if (account.getPerson() != null) {
            person = new OwnerProfileOptionDTO(
                    account.getPerson().getAliasName(),
                    account.getPerson().getName(),
                                        securePhotoUrlOrNull(account.getPerson().getPhotoUrl()),
                    "PERSON"
            );
        }

        var placeOptions = places.stream()
                .map(place -> new OwnerProfileOptionDTO(
                        place.getAliasName(),
                        place.getName(),
                        securePhotoUrlOrNull(place.getPhotoUrl()),
                        "PLACE"
                ))
                .toList();

        var eventOptions = events.stream()
                .map(event -> new OwnerProfileOptionDTO(
                        event.getAliasName(),
                        event.getName(),
                        securePhotoUrlOrNull(event.getPhotoUrl()),
                        "EVENT"
                ))
                .toList();

        var communityOptions = communities.stream()
                .map(community -> new OwnerProfileOptionDTO(
                        community.aliasName(),
                        community.name(),
                        securePhotoUrlOrNull(community.photoUrl()),
                        "COMMUNITY"
                ))
                .toList();

        var serviceProviderOptions = serviceProvider
                .map(profile -> List.of(new OwnerProfileOptionDTO(
                        profile.aliasName(),
                        profile.name(),
                        securePhotoUrlOrNull(profile.photoUrl()),
                        "SERVICE_PROVIDER"
                )))
                .orElseGet(List::of);

        return new OwnerProfileOptionsResponseDTO(
                person,
                placeOptions,
                eventOptions,
                communityOptions,
                serviceProviderOptions
        );
    }

    public OwnerLinkableEntitiesResponseDTO toOwnerLinkableEntitiesResponseDTO(
            List<Service> services,
            List<Product> products,
            List<Announcement> announcements,
            List<Activity> activities
    ) {
        var serviceOptions = services.stream()
                .map(service -> new OwnerLinkableEntityOptionDTO(
                        service.getSlug(),
                        service.getTitle(),
                        firstSecurePhotoUrl(service.getPhotoUrls()),
                        "SERVICE"
                ))
                .toList();

        var productOptions = products.stream()
                .map(product -> new OwnerLinkableEntityOptionDTO(
                        product.getSlug(),
                        product.getTitle(),
                        firstSecurePhotoUrl(product.getPhotoUrls()),
                        "PRODUCT"
                ))
                .toList();

        var announcementOptions = announcements.stream()
                .map(announcement -> new OwnerLinkableEntityOptionDTO(
                        announcement.getSlug(),
                        announcement.getTitle(),
                        firstSecurePhotoUrl(announcement.getPhotoUrls()),
                        "ANNOUNCEMENT"
                ))
                .toList();

        var activityOptions = activities.stream()
                .map(activity -> new OwnerLinkableEntityOptionDTO(
                        activity.getSlug(),
                        activity.getTitle(),
                        firstSecurePhotoUrl(activity.getPhotoUrls()),
                        "ACTIVITY"
                ))
                .toList();

        return new OwnerLinkableEntitiesResponseDTO(
                serviceOptions,
                productOptions,
                announcementOptions,
                activityOptions
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }

    private String securePhotoUrlOrNull(String photoPath) {
        return photoPath == null ? null : generateSecurePhotoUrl(photoPath);
    }

    private String firstSecurePhotoUrl(List<String> photoPaths) {
        if (photoPaths == null || photoPaths.isEmpty()) {
            return null;
        }

        return securePhotoUrlOrNull(photoPaths.get(0));
    }
}
