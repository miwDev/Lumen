package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.zona.ZonaRequestDTO;
import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.entity.Zona;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ZonaMapper {

    /**
     * De Entidad a ResponseDTO
     *
     * @param zona the zona
     * @return the zona response dto
     */
    @Mapping(source = "cementerio.id", target = "cementerioId")
    ZonaResponseDTO toResponseDTO(Zona zona);

    /**
     * De RequestDTO a Entidad
     *
     * @param requestDTO the request dto
     * @return the zona
     */
    @Mapping(target = "id", ignore = true) // El ID lo genera la DB
    @Mapping(target = "parcelas", ignore = true) // La lista empieza vacía y se hace el set en el servicio
    @Mapping(source = "cementerioId", target = "cementerio.id")
// convierte el id en un objeto vacio cementerio con esa id
    Zona toEntity(ZonaRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcelas", ignore = true)
    @Mapping(source = "cementerioId", target = "cementerio.id")
    void updateZonaFromDTO(ZonaRequestDTO zonaRequestDTO, @MappingTarget Zona zona);
}