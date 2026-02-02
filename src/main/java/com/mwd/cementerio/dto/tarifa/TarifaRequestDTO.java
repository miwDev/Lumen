package com.mwd.cementerio.dto.tarifa;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TarifaRequestDTO {
    @NotNull
    private Long servicioId;
    @NotNull
    private Long cementerioId;

    private Integer anio; // En tu entidad vi que este campo existe

    @NotNull
    @PositiveOrZero
    private BigDecimal precio;

    private boolean activo = true;
}