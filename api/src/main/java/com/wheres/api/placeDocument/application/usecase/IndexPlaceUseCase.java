package com.wheres.api.placeDocument.application.usecase;

import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.placeDocument.domain.repository.PlaceDocumentRepository;
import org.springframework.stereotype.Service;

@Service
public class IndexPlaceUseCase {

    private final PlaceDocumentRepository placeDocumentRepository;
    private final FollowRepository followRepository;

    public IndexPlaceUseCase(PlaceDocumentRepository placeDocumentRepository, FollowRepository followRepository) {
        this.placeDocumentRepository = placeDocumentRepository;
        this.followRepository = followRepository;
    }

    public void execute(Place place) {
        Long followerCount = followRepository.countFollowers(TargetType.PLACE, place.getId());
        placeDocumentRepository.save(place, followerCount);
    }

}
