package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.servicio.ServicioRequestDTO;
import com.mwd.cementerio.dto.servicio.ServicioResponseDTO;
import com.mwd.cementerio.entity.Servicio;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ServicioMapper {

    Servicio toEntity(ServicioRequestDTO dto);

    ServicioResponseDTO toDTO(Servicio entity);
}