package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.City;
import com.whereslist.api.repository.CityRepository;

@Validated
@Service
public class CityService {
	private final CityRepository cityRepository;

	public CityService(CityRepository cityRepository) {
		this.cityRepository = cityRepository;
	}

	public Page<City> listPageable(Pageable pageable) {
		return cityRepository.findAll(pageable);
	}

	public List<City> list() {
		return cityRepository.findAll();
	}

	public Optional<City> findById(Long id) {
		return cityRepository.findById(id);
	}
}
