package com.whereslist.api.openingHour.application.usecase;

import com.whereslist.api.openingHour.domain.entity.OpeningHour;
import com.whereslist.api.openingHour.domain.repository.OpeningHourRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CreateOpeningHourUseCase {
    private final OpeningHourRepository openingHourRepository;

    public CreateOpeningHourUseCase(OpeningHourRepository openingHourRepository) {
        this.openingHourRepository = openingHourRepository;
    }

    public OpeningHour execute(OpeningHour openingHour) {
        return openingHourRepository.save(openingHour);
    }
}
