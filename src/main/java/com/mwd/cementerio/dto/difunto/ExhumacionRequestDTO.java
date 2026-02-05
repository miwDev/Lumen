package com.mwd.cementerio.dto.difunto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExhumacionRequestDTO {
    @NotNull(message = "El difunto es obligatorio")
    private Long difuntoId;

    @NotNull(message = "La nueva parcela destino es obligatoria")
    private Long nuevaParcelaId;
}