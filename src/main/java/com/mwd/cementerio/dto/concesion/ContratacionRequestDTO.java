package com.mwd.cementerio.dto.concesion;

import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContratacionRequestDTO {

    private ClienteRequestDTO cliente;
    private List<Long> parcelasIds;
    private LocalDate fechaCaducidad;
    private BigDecimal totalCalculado;
}