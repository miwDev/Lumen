package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.localidad.LocalidadResponse;
import com.mwd.cementerio.dto.provincia.ProvinciaResponse;
import com.mwd.cementerio.entity.Localidad;
import com.mwd.cementerio.entity.Provincia;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface geoMapper {

    // Como los campos 'id' y 'nombre' coinciden, no hace falta @Mapping
    ProvinciaResponse toProvinciaResponse(Provincia provincia);

    // Mapeamos el nombre de la provincia al campo 'nombreProv' del DTO
    @Mapping(source = "provincia.nombre", target = "nombreProv")
    LocalidadResponse toLocalidadResponse(Localidad localidad);

}