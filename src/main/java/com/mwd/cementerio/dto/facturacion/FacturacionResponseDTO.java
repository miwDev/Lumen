package com.mwd.cementerio.dto.facturacion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacturacionResponseDTO {

    private Long id;
    private String nombre;
    private String apellido;
    private String dni;
    private String direccion;
    private String numeroFactura;
    private LocalDateTime fechaEmision;
    private BigDecimal importe;
    private Boolean pagada;
    private Long clienteId;
    private Long pagoId;
}