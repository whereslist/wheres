package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GetNearbyNeighborhoodAlertsUseCase {

    private static final int DEFAULT_LIMIT = 50;

    private final SpringDataNeighborhoodAlertRepository repository;
    private final NeighborhoodAlertMapper mapper;

    public GetNearbyNeighborhoodAlertsUseCase(SpringDataNeighborhoodAlertRepository repository,
                                           NeighborhoodAlertMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<NeighborhoodAlert> execute(BigDecimal lat, BigDecimal lon, Double radiusKm) {
        double radius = radiusKm != null ? radiusKm : 10.0;
        return repository.findNearbyActive(lat.doubleValue(), lon.doubleValue(), radius, DEFAULT_LIMIT)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
