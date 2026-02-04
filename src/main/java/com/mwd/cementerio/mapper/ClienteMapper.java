package com.mwd.cementerio.mapper;

import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import com.mwd.cementerio.entity.Cliente;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClienteMapper {

    @Mapping(target = "roleName", source = "role.name")
    ClienteResponseDTO toResponseDTO(Cliente cliente);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "concesiones", ignore = true)
    @Mapping(target = "role", ignore = true)
    Cliente toEntity(ClienteRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "concesiones", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateClienteFromDTO(ClienteRequestDTO dto, @MappingTarget Cliente entity);
}