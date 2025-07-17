package com.whereslist.api.search.domain.repository;

import com.whereslist.api.search.application.dto.SearchResponseDTO;

import java.io.IOException;

public interface SearchRepository {
    SearchResponseDTO search(String query, int page) throws IOException;
}
