package com.mwd.cementerio.dto.servicioRealizado;

import com.mwd.cementerio.entity.TipoServicio;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SRealizadoResponseDTO {
    private Long id;
    private Long servicioId;
    private TipoServicio servicioTipo;

    private Long parcelaId;

    private LocalDate fechaRealizacion;
    private BigDecimal precio;

    private Long facturaId; // Puede ser null
}