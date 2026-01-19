package com.mwd.cementerio.dto.parcela;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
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
    @Column(nullable = false)
    @NotNull
    @Min(0)
    private Double coordenadaX;

    @Column(nullable = false)
    @NotNull
    @Min(0)
    private Double coordenadaY;

    @Column(nullable = false)
    @NotNull
    @Min(1)
    private int capacidad;
}
