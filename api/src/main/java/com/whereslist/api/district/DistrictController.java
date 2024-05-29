package com.whereslist.api.district;

import java.util.List;

import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/public/districts")
public class DistrictController {
	private DistrictService districtService;
	private final DistrictResponseMapper districtResponseMapper;

	public DistrictController(DistrictService districtService, DistrictResponseMapper districtResponseMapper) {
		this.districtService = districtService;
		this.districtResponseMapper = districtResponseMapper;
	}

	@GetMapping("/by-city/{cityId}")
	public @ResponseBody List<DistrictResponseDTO> listByCity(@PathVariable @NotNull @Positive @NonNull Long cityId) {
		return districtService.listByCity(cityId).stream().map(districtResponseMapper::toDTO).toList();
	}

}
