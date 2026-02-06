package com.mwd.cementerio.dto.parcela;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelaRequestDTO {
    @NotNull
    @Min(0)
    private Double coordenadaX;

    @NotNull
    @Min(0)
    private Double coordenadaY;

    @NotNull
    @Min(0)
    private Double ancho;

    @NotNull
    @Min(0)
    private Double alto;

    @NotBlank
    //@Pattern con la sintax de la foto AAAAA.jpg/png...etc #TODO
    private String foto;

    @NotNull
    @Min(1)
    private int capacidad;

    private Long concesionId;

    @NotNull
    private Long zonaId;
}
