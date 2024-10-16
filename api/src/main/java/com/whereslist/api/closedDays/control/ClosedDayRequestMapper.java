package com.whereslist.api.closedDays.control;

import com.whereslist.api.closedDays.boundary.ClosedDayRequestDTO;
import com.whereslist.api.closedDays.entity.ClosedDay;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClosedDayRequestMapper {

	public List<ClosedDay> toClosedDays(List<ClosedDayRequestDTO> closedDays) {
		return closedDays.stream().map(this::toClosedDay).toList();
	}

	public ClosedDay toClosedDay(ClosedDayRequestDTO closedDayRequestDTO) {

		if (closedDayRequestDTO == null) {
			return null;
		}

		ClosedDay closedDay = new ClosedDay();

		if (closedDayRequestDTO.dayOfWeek() > 0 && closedDayRequestDTO.dayOfWeek() < 8) {
			closedDay.setDayOfWeek(closedDayRequestDTO.dayOfWeek());
		}

		return closedDay;
	}

}
