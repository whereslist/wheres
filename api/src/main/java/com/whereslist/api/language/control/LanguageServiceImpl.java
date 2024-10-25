package com.whereslist.api.language.control;

import com.whereslist.api.language.boundary.LanguageResponseDTO;
import com.whereslist.api.language.boundary.LanguageService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class LanguageServiceImpl implements LanguageService {

    private final LanguageRepository languageRepository;
    private final LanguageResponseMapper languageResponseMapper;

    public LanguageServiceImpl(LanguageRepository languageRepository,
                               LanguageResponseMapper languageResponseMapper) {
        this.languageRepository = languageRepository;
        this.languageResponseMapper = languageResponseMapper;
    }

    @Override
    public List<LanguageResponseDTO> listByLanguage() {
       return this.languageRepository.findAll().stream().map(languageResponseMapper::toDTO).toList();
    }

}
