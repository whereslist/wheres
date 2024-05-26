package com.whereslist.api.closedDays;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
public class ClosedDayService {
	private final ClosedDayRepository closedDayRepository;
	private final ClosedDayRequestMapper closedDayRequestMapper;

	public ClosedDayService(ClosedDayRepository closedDayRepository, ClosedDayRequestMapper closedDayRequestMapper) {
		this.closedDayRepository = closedDayRepository;
		this.closedDayRequestMapper = closedDayRequestMapper;
	}

	@Transactional
	public ClosedDay create(ClosedDayRequestDTO closedDayRequestDTO) {
		ClosedDay closedDay = closedDayRequestMapper.toClosedDay(closedDayRequestDTO);

		return closedDayRepository.save(closedDay);
	}

}
