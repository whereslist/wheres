package com.wheres.api.ingestion.application.gateway;

import com.wheres.api.ingestion.application.dto.OverturePoiDTO;

import java.util.stream.Stream;

/**
 * Reads Overture Maps places data from an external source.
 */
public interface OvertureDataGateway {

    /**
     * Reads POIs from the given source path (GeoJSON file path or URL),
     * filtered by bounding box.
     *
     * @param sourcePath path to the GeoJSON file
     * @param minLat     south boundary
     * @param maxLat     north boundary
     * @param minLon     west boundary
     * @param maxLon     east boundary
     * @return stream of POI DTOs within the bounding box
     */
    Stream<OverturePoiDTO> readPois(String sourcePath,
                                    double minLat, double maxLat,
                                    double minLon, double maxLon);
}
