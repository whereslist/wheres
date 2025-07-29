package com.whereslist.api.openingHour.boundary;

import com.whereslist.api.openingHour.entity.OpeningHour;

import java.util.List;
import java.util.Optional;

public interface OpeningHourService {

    List<OpeningHour> listForPlace(Long placeId);

    Optional<OpeningHour> findById(Long id);

    OpeningHour create(OpeningHourRequestDTO openingHourRequestDTO);

    OpeningHour createForPlace(Long placeId, OpeningHour openingHour);

    OpeningHour update(Long openingHourId, OpeningHour updatedOpeningHour);

    void deleteForPlace(Long openingHourId, Long placeId);
}
