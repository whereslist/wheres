package com.whereslist.api.openingHour;

import com.whereslist.api.place.Place;
import com.whereslist.api.place.PlaceRepository;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class OpeningHourService {
    private final OpeningHourRepository openingHourRepository;
    private final OpeningHourRequestMapper openingHourRequestMapper;
    private final PlaceRepository placeRepository;

    public OpeningHourService(OpeningHourRepository openingHourRepository,
                              OpeningHourRequestMapper openingHourRequestMapper, PlaceRepository placeRepository) {
        this.openingHourRepository = openingHourRepository;
        this.openingHourRequestMapper = openingHourRequestMapper;
        this.placeRepository = placeRepository;
    }

    public Page<OpeningHour> listPageable(@NonNull Pageable pageable) {
        return openingHourRepository.findAll(pageable);
    }

    public List<OpeningHour> list() {
        return openingHourRepository.findAll();
    }

    public List<OpeningHour> listForPlace(@NonNull Long placeId) {
        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        return place.getInformation().getWeeklyOpeningHours().getOpeningHours();
    }

    public Optional<OpeningHour> findById(@NonNull Long id) {
        return openingHourRepository.findById(id);
    }

    @Transactional
    public OpeningHour create(OpeningHourRequestDTO openingHourRequestDTO) {
        OpeningHour openingHour = openingHourRequestMapper.toOpeningHour(openingHourRequestDTO);

        return openingHourRepository.save(openingHour);
    }

    @Transactional
    public OpeningHour createForPlace(@NonNull Long placeId, OpeningHour openingHour) {

        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        place.getInformation().getWeeklyOpeningHours().addOpeningHours(openingHour.getDayOfWeek(), openingHour);

        return openingHourRepository.save(openingHour);
    }

    public OpeningHour update(@NonNull Long openingHourId, OpeningHour updatedOpeningHour) {

        OpeningHour openingHour = openingHourRepository.findById(openingHourId)
                .orElseThrow(() -> new RecordNotFoundException(openingHourId));

        openingHour.setDayOfWeek(updatedOpeningHour.getDayOfWeek());
        openingHour.setOpeningTime(updatedOpeningHour.getOpeningTime());
        openingHour.setClosingTime(updatedOpeningHour.getClosingTime());

        return openingHourRepository.save(openingHour);
    }

    public void deleteForPlace(@NonNull Long openingHourId, @NonNull Long placeId) {

        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        OpeningHour openingHour = openingHourRepository.findById(openingHourId)
                .orElseThrow(() -> new RecordNotFoundException(openingHourId));

        place.getInformation().getWeeklyOpeningHours().removeOpeningHours(openingHour.getDayOfWeek(), openingHour);

        openingHourRepository.delete(openingHour);
    }
}
