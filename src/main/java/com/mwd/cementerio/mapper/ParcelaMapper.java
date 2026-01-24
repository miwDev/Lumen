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


    @Mapping(source = "zona.id", target = "zonaId")
    ParcelaResponseDTO toResponseDTO(Parcela parcela);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "difuntos", ignore = true)
    @Mapping(target = "serviciosRealizados", ignore = true)
    @Mapping(target = "concesion.id", source = "concesionId")
    Parcela toEntity(ParcelaRequestDTO requestDTO);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "difuntos", ignore = true)
    @Mapping(target = "serviciosRealizados", ignore = true)
    @Mapping(target = "concesion.id", source = "concesionId")
    @Mapping(target = "zona.id", source = "zonaId")
    void updateParcelaFromDTO(ParcelaRequestDTO parcelaRequestDTO, @MappingTarget Parcela parcela);
}
