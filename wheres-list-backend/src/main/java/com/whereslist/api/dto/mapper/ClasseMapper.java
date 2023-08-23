package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.ClasseDTO;
import com.whereslist.api.model.Classe;
import com.whereslist.api.model.Text;

@Component
public class ClasseMapper {

	public ClasseDTO toDTO(Classe classe) {

		if (classe == null) {
			return null;
		}

		return new ClasseDTO(classe.getId(), classe.getName());
	}

	public Classe toClasse(ClasseDTO classeDTO, Text text) {
		if (classeDTO == null) {
			return null;
		}
		Classe classe = new Classe();
		if (classeDTO.id() != null) {
			classe.setId(classeDTO.id());
		}
		if (classeDTO.name() != null) {
			classe.setName(classeDTO.name());
		}
		return classe;
	}

}
