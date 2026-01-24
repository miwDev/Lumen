package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoResponseDTO;
import com.mwd.cementerio.entity.Difunto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DifuntoMapper {


    @Mapping(source = "parcela.id", target = "parcelaId")
    DifuntoResponseDTO toResponseDTO(Difunto difunto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcela.id", source = "parcelaId")
    Difunto toEntity(DifuntoRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcela", ignore = true)
    void updateDifuntoFromDTO(DifuntoRequestDTO dto, @MappingTarget Difunto difunto);

}
