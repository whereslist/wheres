package com.whereslist.api.district.boundary;

import com.whereslist.api.district.control.DistrictResponseMapper;
import com.whereslist.api.district.DistrictService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/districts")
public class DistrictController {
	private final DistrictService districtService;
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
