package com.wheres.api.search.domain.gateway;

import com.wheres.api.search.application.dto.SearchResponseDTO;

import java.io.IOException;

public interface SearchGateway {
    SearchResponseDTO search(String query, int page) throws IOException;
}
