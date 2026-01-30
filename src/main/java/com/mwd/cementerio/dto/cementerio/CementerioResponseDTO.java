package com.mwd.cementerio.dto.cementerio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CementerioResponseDTO {
    private Long id;
    private String nombre;
    private String telefono;
    private String direccion;
    private String localidadNombre;
    private String localidadId;
    private String mapaUrl;
    private String ayuntamientoNombre;
    private Long ayuntamientoId;
}