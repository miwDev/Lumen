package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AyuntamientoMapper {

    @Mapping(source = "localidad.nombre", target = "localidadNombre")
    @Mapping(source = "role.name", target = "roleName")
    AyuntamientoResponseDTO toResponseDTO(Ayuntamiento ayuntamiento);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "cementerios", ignore = true)
    @Mapping(source = "localidadId", target = "localidad.id")
    Ayuntamiento toEntity(AyuntamientoRequestDTO requestDTO);
}
