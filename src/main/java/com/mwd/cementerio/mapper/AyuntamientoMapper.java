package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.service.AyuntamientoService;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface AyuntamientoMapper {

    @Mapping(source = "localidad.nombre", target = "localidadNombre")
    @Mapping(source = "localidad.id", target = "localidadId")
    @Mapping(source = "role.name", target = "roleName")
    AyuntamientoResponseDTO toResponseDTO(Ayuntamiento ayuntamiento);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "cementerios", ignore = true)
    @Mapping(source = "localidadId", target = "localidad.id")
    Ayuntamiento toEntity(AyuntamientoRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "cementerios", ignore = true)
    @Mapping(target = "localidad", ignore = true)
    void updateAyuntamientoFromDTO(AyuntamientoRequestDTO aytoDTO, @MappingTarget Ayuntamiento ayto);

}
