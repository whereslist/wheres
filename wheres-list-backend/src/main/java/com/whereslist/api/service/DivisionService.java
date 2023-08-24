package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.Division;
import com.whereslist.api.model.Section;
import com.whereslist.api.repository.DivisionRepository;
import com.whereslist.api.repository.SectionRepository;

import jakarta.persistence.EntityNotFoundException;

@Validated
@Service
public class DivisionService {
	private final DivisionRepository divisionRepository;
	private final SectionRepository sectionRepository;

	public DivisionService(DivisionRepository divisionRepository, SectionRepository sectionRepository) {
		this.divisionRepository = divisionRepository;
		this.sectionRepository = sectionRepository;
	}

	public Page<Division> listPageable(Pageable pageable) {
		return divisionRepository.findAll(pageable);
	}

	public List<Division> list() {
		return divisionRepository.findAll();
	}

	public List<Division> listByLanguage(String languageCode) {
		return divisionRepository.findByTextTranslationsLanguageLanguageCode(languageCode);
	}

	public List<Division> listBySection(Long sectionId) {
		Section section = sectionRepository.findById(sectionId)
				.orElseThrow(() -> new EntityNotFoundException("Section not found with ID: " + sectionId));
		return divisionRepository.findBySection(section);
	}

	public List<Division> listBySectionAndLanguage(Long sectionId, String languageCode) {
		Section section = sectionRepository.findById(sectionId)
				.orElseThrow(() -> new EntityNotFoundException("Section not found with ID: " + sectionId));
		return divisionRepository.findBySectionAndTextTranslationsLanguageLanguageCode(section, languageCode);
	}

	public Optional<Division> findById(Long id) {
		return divisionRepository.findById(id);
	}
}
