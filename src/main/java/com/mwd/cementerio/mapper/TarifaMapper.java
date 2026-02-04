package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.tarifa.TarifaRequestDTO;
import com.mwd.cementerio.dto.tarifa.TarifaResponseDTO;
import com.mwd.cementerio.entity.Tarifa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TarifaMapper {

    @Mapping(target = "servicio.id", source = "servicioId")
    @Mapping(target = "cementerio.id", source = "cementerioId")
    @Mapping(target = "id", ignore = true)
    Tarifa toEntity(TarifaRequestDTO dto);

    @Mapping(source = "servicio.id", target = "servicioId")
    @Mapping(source = "servicio.tipo", target = "servicioTipo")
    @Mapping(source = "cementerio.id", target = "cementerioId")
    TarifaResponseDTO toDTO(Tarifa entity);

    @Mapping(target = "servicio.id", source = "servicioId")
    @Mapping(target = "cementerio.id", source = "cementerioId")
    @Mapping(target = "id", ignore = true)
    void updateEntity(TarifaRequestDTO dto, @MappingTarget Tarifa entity);
}