package com.whereslist.api.language.control;

import com.whereslist.api.language.boundary.LanguageService;

public class LanguageServiceImpl implements LanguageService {

    private final LanguageRepository languageRepository;

    public LanguageServiceImpl(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

}
