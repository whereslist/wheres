package com.wheres.api.search.domain.gateway;

import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.entity.SearchResults;

import java.io.IOException;

public interface SearchGateway {

    SearchResults search(String query, int page) throws IOException;

    SearchPlacesResults searchPlaces(String query, int page) throws IOException;
}
