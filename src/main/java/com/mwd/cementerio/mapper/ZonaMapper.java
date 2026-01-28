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
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcelas", ignore = true)
    @Mapping(source = "cementerioId", target = "cementerio.id")
    Zona toEntity(ZonaRequestDTO requestDTO);

    // Añade los ignores en updateZonaFromDTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parcelas", ignore = true)
    @Mapping(target = "cementerio", ignore = true)
    void updateZonaFromDTO(ZonaRequestDTO dto, @MappingTarget Zona entity);
}