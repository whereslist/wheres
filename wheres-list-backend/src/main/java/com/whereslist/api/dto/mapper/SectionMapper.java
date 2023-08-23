package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.SectionDTO;
import com.whereslist.api.model.Section;
import com.whereslist.api.model.Text;

@Component
public class SectionMapper {
	
	public SectionDTO toDTO(Section section) {

		if (section == null) {
			return null;
		}

		return new SectionDTO(section.getId(), section.getName());
	}

	public Section toSection(SectionDTO sectionDTO, Text text) {
		if (sectionDTO == null) {
			return null;
		}
		Section section = new Section();
		if (sectionDTO.id() != null) {
			section.setId(sectionDTO.id());
		}
		if (sectionDTO.name() != null) {
			section.setName(sectionDTO.name()); 
		}
		return section;
	}

}
