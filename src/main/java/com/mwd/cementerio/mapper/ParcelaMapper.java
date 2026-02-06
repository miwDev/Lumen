package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;
import com.mwd.cementerio.entity.Parcela;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ParcelaMapper {

    /**
     * De Entidad a ResponseDTO
     * Extraemos el nombre y el tipo del objeto Zona anidado
     */
    @Mapping(source = "concesion.id", target = "concesionId")
    @Mapping(source = "zona.nombre", target = "zonaNombre")
    @Mapping(source = "zona.tipo", target = "zonaTipo")
    @Mapping(source = "zona.id", target = "zonaId")
    ParcelaResponseDTO toResponseDTO(Parcela parcela);

    /**
     * De RequestDTO a Entidad
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "difuntos", ignore = true)
    @Mapping(target = "serviciosRealizados", ignore = true)
    @Mapping(source = "concesionId", target = "concesion.id")
    @Mapping(source = "zonaId", target = "zona.id")
    Parcela toEntity(ParcelaRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "difuntos", ignore = true)
    @Mapping(target = "serviciosRealizados", ignore = true)
    @Mapping(target = "zona", ignore = true)
    @Mapping(target = "concesion", ignore = true)
    void updateParcelaFromDTO(ParcelaRequestDTO dto, @MappingTarget Parcela entity);
}