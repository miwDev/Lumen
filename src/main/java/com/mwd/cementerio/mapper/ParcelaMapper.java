package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;
import com.mwd.cementerio.entity.Parcela;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ParcelaMapper {


    @Mapping(source = "zona.id", target = "zonaId")
    @Mapping(source = "concesion.id", target = "concesionId")
    ParcelaResponseDTO toResponseDTO(Parcela parcela);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "difuntos", ignore = true)
    @Mapping(target = "serviciosRealizados", ignore = true)
    @Mapping(target = "concesion.id", source = "concesionId")
    Parcela toEntity(ParcelaRequestDTO requestDTO);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "difuntos", ignore = true)
    @Mapping(target = "serviciosRealizados", ignore = true)
    @Mapping(target = "concesion", ignore = true)
    @Mapping(target = "zona", ignore = true)
        // Ignoramos objeto completo
    void updateParcelaFromDTO(ParcelaRequestDTO dto, @MappingTarget Parcela parcela);
}
