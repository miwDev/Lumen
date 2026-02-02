package com.mwd.cementerio.dto.servicio;

import com.mwd.cementerio.entity.TipoServicio;
import lombok.Data;

@Data
public class ServicioResponseDTO {
    private Long id;
    private TipoServicio tipo;
}