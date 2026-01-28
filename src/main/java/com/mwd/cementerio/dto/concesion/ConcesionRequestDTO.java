package com.mwd.cementerio.dto.concesion;

import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcesionRequestDTO {

    @NotNull
    @PastOrPresent
    private LocalDate fechaCompra;

    //@FutureThanCompra #TODO
    private LocalDate fechaCaducidad;

    @PositiveOrZero
    @DecimalMin("0.0")
    private BigDecimal precio;

    @NotNull
    private boolean vencido;


    private Long clienteId;

}
