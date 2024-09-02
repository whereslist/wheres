package com.whereslist.api.shared.schedule;


import com.whereslist.api.place.Place;
import com.whereslist.api.place.PlaceElasticsearchRepository;
import com.whereslist.api.place.PlaceRepository;
import com.whereslist.api.place.PlaceRequestMapper;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Service
public class ElasticsearchSynchronizer {

    private final PlaceRepository placeRepository;
    private final PlaceElasticsearchRepository placeElasticsearchRepository;
    private final PlaceRequestMapper placeRequestMapper;

    public ElasticsearchSynchronizer(PlaceRepository placeRepository, PlaceElasticsearchRepository placeElasticsearchRepository, PlaceRequestMapper placeRequestMapper) {
        this.placeRepository = placeRepository;
        this.placeElasticsearchRepository = placeElasticsearchRepository;
        this.placeRequestMapper = placeRequestMapper;
    }

    @Scheduled(cron = "0 */3 * * * *")
    @Transactional
    public void sync() {
        this.syncPlaces();
    }

    private void syncPlaces() {

        Specification<Place> placeSpecification = (root, criteriaQuery, criteriaBuilder) ->
                getModificationDatePredicate(criteriaBuilder, root);
        List<Place> places;
        if (placeElasticsearchRepository.count() == 0) {
            places = placeRepository.findAll();
        } else {
            places = placeRepository.findAll(placeSpecification);
        }
        for (Place place : places) {
            placeElasticsearchRepository.save(this.placeRequestMapper.toPlaceDocument(place));
        }
    }

    private static Predicate getModificationDatePredicate(CriteriaBuilder cb, Root<?> root) {
        Expression<Timestamp> currentTime;
        currentTime = cb.currentTimestamp();
        Expression<Timestamp> currentTimeMinus = cb.literal(new Timestamp(System.currentTimeMillis() -
                (180_000)));
        return cb.between(root.<Date>get("modificationDate"),
                currentTimeMinus,
                currentTime
        );
    }
}