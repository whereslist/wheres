package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.openingHour.application.dto.OpeningHourDTO;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.domain.entity.WeeklyOpeningHours;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Use case for updating the opening hours of a place.
 * Replaces all existing opening hours with the provided list.
 */
@Service
public class UpdatePlaceOpeningHoursUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public UpdatePlaceOpeningHoursUseCase(
            PlaceRepository placeRepository,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            ApplicationEventPublisher eventPublisher) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void execute(String placeAlias, List<OpeningHourDTO> openingHourDTOs) {
        var currentUser = getCurrentAccountUseCase.execute();
        Place place = placeRepository.findByAliasName(placeAlias)
                .orElseThrow(() -> new RecordNotFoundException(placeAlias));

        if (!Objects.equals(place.getPlaceOwnerAccountId(), currentUser.getId())) {
            throw new AccessForbiddenException();
        }

        // Create new weekly opening hours, replacing the old ones
        WeeklyOpeningHours weeklyOpeningHours = place.getWeeklyOpeningHours();
        if (weeklyOpeningHours == null) {
            weeklyOpeningHours = new WeeklyOpeningHours();
            place.setWeeklyOpeningHours(weeklyOpeningHours);
        }

        // Clear existing opening hours
        List<OpeningHour> existingHours = weeklyOpeningHours.getOpeningHours();
        if (existingHours != null) {
            existingHours.clear();
        } else {
            weeklyOpeningHours.setOpeningHours(new ArrayList<>());
        }

        // Add new opening hours
        if (openingHourDTOs != null) {
            for (OpeningHourDTO dto : openingHourDTOs) {
                OpeningHour openingHour = OpeningHour.builder()
                        .dayOfWeek(dto.dayOfWeek())
                        .openingTime(dto.openingTime())
                        .closingTime(dto.closingTime())
                        .build();
                weeklyOpeningHours.addOpeningHour(dto.dayOfWeek(), openingHour);
            }
        }

        eventPublisher.publishEvent(new PlaceSavedEvent(place));
        placeRepository.save(place);
    }
}
