package com.mwd.cementerio.dto.tarifa;

import com.mwd.cementerio.entity.TipoServicio;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TarifaResponseDTO {
    private Long id;
    private Long servicioId;
    private TipoServicio servicioTipo; // Útil para mostrar qué servicio es
    private Long cementerioId;
    private Integer anio;
    private BigDecimal precio;
    private boolean activo;
}