package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.cementerio.CementerioRequestDTO;
import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.entity.Cementerio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CementerioMapper {

    @Mapping(source = "ayuntamiento.id", target = "ayuntamientoId")
    @Mapping(source = "ayuntamiento.nombre", target = "ayuntamientoNombre")
    @Mapping(source = "ayuntamiento.localidad.nombre", target = "localidadNombre")
    CementerioResponseDTO toResponseDTO(Cementerio cementerio);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "zonas", ignore = true)
    @Mapping(target = "tarifas", ignore = true)
    @Mapping(source = "ayuntamientoId", target = "ayuntamiento.id")
    Cementerio toEntity(CementerioRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "zonas", ignore = true)
    @Mapping(target = "tarifas", ignore = true)
    @Mapping(source = "ayuntamientoId", target = "ayuntamiento.id")
    void updateCementerioFromDTO(CementerioRequestDTO cementerioRequestDTO, @MappingTarget Cementerio cementerio);
}