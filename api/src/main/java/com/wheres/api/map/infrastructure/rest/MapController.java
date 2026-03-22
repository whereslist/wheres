package com.wheres.api.map.infrastructure.rest;

import com.wheres.api.map.application.dto.MapItemResponseDTO;
import com.wheres.api.map.application.usecase.GetLiveMapItemsUseCase;
import com.wheres.api.map.domain.model.MapTimeFilter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MapController {

    private final GetLiveMapItemsUseCase getLiveMapItemsUseCase;

    public MapController(GetLiveMapItemsUseCase getLiveMapItemsUseCase) {
        this.getLiveMapItemsUseCase = getLiveMapItemsUseCase;
    }

    @GetMapping("/api/auth/map/live")
    public ResponseEntity<List<MapItemResponseDTO>> getLiveMapItems(
            @RequestParam double swLat,
            @RequestParam double swLon,
            @RequestParam double neLat,
            @RequestParam double neLon,
            @RequestParam(defaultValue = "NOW") MapTimeFilter timeFilter) {
        return ResponseEntity.ok(getLiveMapItemsUseCase.execute(swLat, swLon, neLat, neLon, timeFilter));
    }
}
