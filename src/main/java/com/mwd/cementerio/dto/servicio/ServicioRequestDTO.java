package com.mwd.cementerio.dto.servicio;

import com.mwd.cementerio.entity.TipoServicio;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ServicioRequestDTO {
    @NotNull(message = "El tipo de servicio es obligatorio")
    private TipoServicio tipo;
}