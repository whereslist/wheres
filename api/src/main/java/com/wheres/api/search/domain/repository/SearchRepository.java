package com.wheres.api.search.domain.repository;

import com.wheres.api.search.application.dto.SearchResponseDTO;

import java.io.IOException;

public interface SearchRepository {
    SearchResponseDTO search(String query, int page) throws IOException;
}
