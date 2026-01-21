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

    @Column(nullable = false)
    @NotNull
    @PastOrPresent
    private LocalDate fechaCompra;

    @Column(nullable = false)
    //@FutureThanCompra #TODO
    private LocalDate fechaCaducidad;

    @Column(nullable = false)
    @PositiveOrZero
    @DecimalMin("0.0")
    private BigDecimal precio;

    @Column(nullable = false)
    @NotNull
    private boolean vencido;

}
