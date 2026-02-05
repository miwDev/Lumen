package com.mwd.cementerio.dto.servicioRealizado;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FinalizarServicioDTO {
    private LocalDate fechaRealizacion;
}