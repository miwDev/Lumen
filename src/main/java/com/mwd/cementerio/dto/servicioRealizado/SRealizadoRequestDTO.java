package com.mwd.cementerio.dto.servicioRealizado;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SRealizadoRequestDTO {
    @NotNull
    private Long servicioId;

    @NotNull
    private Long parcelaId;

    @NotNull
    @PastOrPresent
    private LocalDate fechaRealizacion;

    private BigDecimal precio;
}