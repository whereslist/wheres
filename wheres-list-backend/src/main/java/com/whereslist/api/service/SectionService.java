package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Section;
import com.whereslist.api.repository.SectionRepository;

@Validated
@Service
public class SectionService {
	private final SectionRepository sectionRepository;

	public SectionService(SectionRepository sectionRepository) {
		this.sectionRepository = sectionRepository;
	}

	public Page<Section> listPageable(Pageable pageable) {
		return sectionRepository.findAll(pageable);
	}

	public List<Section> list() {
		return sectionRepository.findAll();
	}

	public List<Section> listByLanguage(String languageCode) {
		return sectionRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public Optional<Section> findById(Long id) {
		return sectionRepository.findById(id);
	}
}
