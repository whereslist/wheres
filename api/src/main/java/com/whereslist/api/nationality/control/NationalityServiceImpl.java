package com.whereslist.api.nationality.control;

import com.whereslist.api.nationality.boundary.NationalityService;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class NationalityServiceImpl implements NationalityService {

    private final NationalityRepository nationalityRepository;

    public NationalityServiceImpl(NationalityRepository nationalityRepository) {
        this.nationalityRepository = nationalityRepository;
    }

    @Override
    public Page<Nationality> listPageable(Pageable pageable) {
        return nationalityRepository.findAll(pageable);
    }

    @Override
    public List<Nationality> list() {
        return nationalityRepository.findAll();
    }

    @Override
    public List<Nationality> listByLanguage(String languageCode) {
        return nationalityRepository.findByLanguageCodeForTextTranslations(languageCode);
    }

    @Override
    public Nationality findById(Long id) {
        return nationalityRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}