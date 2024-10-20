package com.whereslist.api.country.control;

import com.whereslist.api.country.boundary.CountryService;
import com.whereslist.api.country.entity.Country;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Validated
@Service
public class CountryServiceImpl implements CountryService {

    private final CountryRepository countryRepository;

    public CountryServiceImpl(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Override
    public Page<Country> listPageable(@NonNull Pageable pageable) {
        return countryRepository.findAll(pageable);
    }

    @Override
    public List<Country> list() {
        return countryRepository.findAll();
    }

    @Override
    public List<Country> listByLanguage(String languageCode) {
        return countryRepository.findByLanguageCodeForTextTranslations(languageCode);
    }

    @Override
    public Optional<Country> findById(@NonNull Long id) {
        return countryRepository.findById(id);
    }
}
