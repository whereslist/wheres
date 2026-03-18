package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GetNearbyCommunityAlertsUseCase {

    private static final int DEFAULT_LIMIT = 50;

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;

    public GetNearbyCommunityAlertsUseCase(SpringDataCommunityAlertRepository repository,
                                           CommunityAlertMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<CommunityAlert> execute(BigDecimal lat, BigDecimal lon, Double radiusKm) {
        double radius = radiusKm != null ? radiusKm : 10.0;
        return repository.findNearbyActive(lat.doubleValue(), lon.doubleValue(), radius, DEFAULT_LIMIT)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
