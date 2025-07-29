package com.whereslist.api.country.boundary;

import com.whereslist.api.country.entity.Country;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CountryService {

	 Page<Country> listPageable(Pageable pageable);

	 List<Country> list();

	 List<Country> listByLanguage(String languageCode);

	 Optional<Country> findById(Long id);
}
