package com.mwd.cementerio.dto.parcela;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelaResponseDTO {
    private Long id;
    private Double coordenadaX;
    private Double coordenadaY;
    private Double alto;
    private Double ancho;
    private int capacidad;
    private String foto;
    private Long concesionId;
    private String zonaNombre;
    private String zonaTipo;
    private Long zonaId;
}
