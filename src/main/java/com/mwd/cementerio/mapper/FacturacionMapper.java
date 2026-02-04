package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.facturacion.FacturacionRequestDTO;
import com.mwd.cementerio.dto.facturacion.FacturacionResponseDTO;
import com.mwd.cementerio.entity.Facturacion;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FacturacionMapper {

    @Mapping(source = "cliente.id", target = "clienteId")
    @Mapping(source = "pago.id", target = "pagoId")
    FacturacionResponseDTO toResponseDTO(Facturacion facturacion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "pago", ignore = true)
    Facturacion toEntity(FacturacionRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "pago", ignore = true)
    void updateFacturacionFromDTO(FacturacionRequestDTO dto, @MappingTarget Facturacion entity);
}