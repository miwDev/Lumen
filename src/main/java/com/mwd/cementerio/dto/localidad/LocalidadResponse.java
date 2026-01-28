package com.mwd.cementerio.dto.localidad;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocalidadResponse {
    private Long id;
    private String nombre;
    private String nombreProv;
}
