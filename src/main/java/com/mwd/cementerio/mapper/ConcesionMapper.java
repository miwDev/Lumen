package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.concesion.ConcesionRequestDTO;
import com.mwd.cementerio.dto.concesion.ConcesionResponseDTO;
import com.mwd.cementerio.entity.Concesion;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ConcesionMapper {

    @Mapping(source = "cliente.id", target = "clienteId")
    @Mapping(source = "pago.id", target = "pagoId")
    ConcesionResponseDTO toResponseDTO(Concesion concesion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcelas", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "pago", ignore = true)
    Concesion toEntity(ConcesionRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcelas", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "pago", ignore = true)
    void updateConcesionFromDTO(ConcesionRequestDTO dto, @MappingTarget Concesion entity);
}