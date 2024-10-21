package com.whereslist.api.openingHour.control;

import com.whereslist.api.openingHour.boundary.OpeningHourRequestDTO;
import com.whereslist.api.openingHour.boundary.OpeningHourService;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.place.control.PlaceRepository;
import com.whereslist.api.place.entity.Place;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class OpeningHourServiceImpl implements OpeningHourService {

    private final OpeningHourRepository openingHourRepository;
    private final OpeningHourRequestMapper openingHourRequestMapper;
    private final PlaceRepository placeRepository;

    public OpeningHourServiceImpl(OpeningHourRepository openingHourRepository,
                                  OpeningHourRequestMapper openingHourRequestMapper,
                                  PlaceRepository placeRepository) {
        this.openingHourRepository = openingHourRepository;
        this.openingHourRequestMapper = openingHourRequestMapper;
        this.placeRepository = placeRepository;
    }

    @Override
    public List<OpeningHour> listForPlace(Long placeId) {
        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        return place.getInformation().getWeeklyOpeningHours().getOpeningHours();
    }

    @Override
    public Optional<OpeningHour> findById(Long id) {
        return openingHourRepository.findById(id);
    }

    @Override
    @Transactional
    public OpeningHour create(OpeningHourRequestDTO openingHourRequestDTO) {
        OpeningHour openingHour = openingHourRequestMapper.toOpeningHour(openingHourRequestDTO);

        return openingHourRepository.save(openingHour);
    }

    @Override
    @Transactional
    public OpeningHour createForPlace(Long placeId, OpeningHour openingHour) {

        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        place.getInformation().getWeeklyOpeningHours().addOpeningHours(openingHour.getDayOfWeek(), openingHour);

        return openingHourRepository.save(openingHour);
    }

    @Override
    @Transactional
    public OpeningHour update(Long openingHourId, OpeningHour updatedOpeningHour) {

        OpeningHour openingHour = openingHourRepository.findById(openingHourId)
                .orElseThrow(() -> new RecordNotFoundException(openingHourId));

        openingHour.setDayOfWeek(updatedOpeningHour.getDayOfWeek());
        openingHour.setOpeningTime(updatedOpeningHour.getOpeningTime());
        openingHour.setClosingTime(updatedOpeningHour.getClosingTime());

        return openingHourRepository.save(openingHour);
    }

    @Override
    @Transactional
    public void deleteForPlace(Long openingHourId, Long placeId) {

        Place place = placeRepository.findById(placeId).orElseThrow(() -> new RecordNotFoundException(placeId));

        OpeningHour openingHour = openingHourRepository.findById(openingHourId)
                .orElseThrow(() -> new RecordNotFoundException(openingHourId));

        place.getInformation().getWeeklyOpeningHours().removeOpeningHours(openingHour.getDayOfWeek(), openingHour);

        openingHourRepository.delete(openingHour);
    }

}