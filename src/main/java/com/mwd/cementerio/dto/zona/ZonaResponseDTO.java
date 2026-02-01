package com.mwd.cementerio.dto.zona;

import com.mwd.cementerio.entity.TipoZona;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZonaResponseDTO {
    private Long id;
    private String nombre;
    private TipoZona tipo;
    private Double precioUnitario;
    private Long cementerioId;
}
