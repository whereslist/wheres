package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.place.application.dto.UpdatePlaceDetailsRequestDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class UpdatePlaceDetailsUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public UpdatePlaceDetailsUseCase(
            PlaceRepository placeRepository,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase,
            ApplicationEventPublisher eventPublisher) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(String placeAliasToUpdate, UpdatePlaceDetailsRequestDTO dto) {

        var currentUser = getCurrentAccountUseCase.execute();
        Place place = placeRepository.findByAliasName(placeAliasToUpdate)
                .orElseThrow(() -> new RecordNotFoundException(placeAliasToUpdate));

        if (!Objects.equals(place.getPlaceOwnerAccountId(), currentUser.getId())) {
            throw new AccessForbiddenException();
        }

        if (dto.name() != null) {
            place.setName(dto.name());
        }

        if (dto.description() != null) {
            place.setDescription(dto.description());
        }

        if (dto.aliasName() != null && !dto.aliasName().equals(place.getAliasName())) {
            validateAliasUniquenessUseCase.execute(dto.aliasName());
            place.setAliasName(dto.aliasName());
        }
        eventPublisher.publishEvent(new PlaceSavedEvent(place));
        placeRepository.save(place);
    }
}