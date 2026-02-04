package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;
import com.mwd.cementerio.entity.ServicioRealizado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ServicioRMapper {

    @Mapping(target = "servicio.id", source = "servicioId")
    @Mapping(target = "parcela.id", source = "parcelaId")
    @Mapping(target = "factura", ignore = true) // Se asigna al facturar
    @Mapping(target = "id", ignore = true)
    ServicioRealizado toEntity(SRealizadoRequestDTO dto);

    @Mapping(source = "servicio.id", target = "servicioId")
    @Mapping(source = "servicio.tipo", target = "servicioTipo")
    @Mapping(source = "parcela.id", target = "parcelaId")
    @Mapping(source = "factura.id", target = "facturaId")
    SRealizadoResponseDTO toDTO(ServicioRealizado entity);

    @Mapping(target = "servicio.id", source = "servicioId")
    @Mapping(target = "parcela.id", source = "parcelaId")
    @Mapping(target = "factura", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEntity(SRealizadoRequestDTO dto, @MappingTarget ServicioRealizado entity);
}