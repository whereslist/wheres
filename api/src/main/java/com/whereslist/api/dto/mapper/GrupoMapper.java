package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.GrupoDTO;
import com.whereslist.api.model.Grupo;

@Component
public class GrupoMapper {

	public GrupoDTO toDTO(Grupo grupo) {

		if (grupo == null) {
			return null;
		}

		return new GrupoDTO(grupo.getId(), grupo.getName());
	}

	public Grupo toGrupo(GrupoDTO grupoDTO) {
		if (grupoDTO == null) {
			return null;
		}
		Grupo grupo = new Grupo();
		if (grupoDTO.id() != null) {
			grupo.setId(grupoDTO.id());
		}
		if (grupoDTO.name() != null) {
			grupo.setName(grupoDTO.name());
		}
		return grupo;
	}

}
