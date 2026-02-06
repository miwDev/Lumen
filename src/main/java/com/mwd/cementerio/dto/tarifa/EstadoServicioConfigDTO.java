package com.mwd.cementerio.dto.tarifa;

import com.mwd.cementerio.entity.TipoServicio;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoServicioConfigDTO {
    private Long servicioId;
    private String servicioNombre;
    private TipoServicio servicioTipo;
    private BigDecimal precio;
    private boolean habilitado;
}