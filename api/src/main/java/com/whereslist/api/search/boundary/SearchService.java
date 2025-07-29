package com.whereslist.api.search.boundary;

import com.whereslist.api.search.entity.SearchResponseDTO;

import java.io.IOException;

public interface SearchService {

    SearchResponseDTO search(String query, int page) throws IOException;

}
