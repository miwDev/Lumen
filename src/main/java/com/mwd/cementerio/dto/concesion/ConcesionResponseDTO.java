package com.mwd.cementerio.dto.concesion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcesionResponseDTO {
    private long id;
    private LocalDate fechaCompra;
    private Local fechaCaducidad;
    private BigDecimal precio;
    private boolean vencido;
    private Long pagoId;
}
