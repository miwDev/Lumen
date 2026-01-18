package com.mwd.cementerio.dto.ayuntamiento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AyuntamientoRequestDTO {
    @NotBlank
    private String nombre;

    @NotBlank
    @Pattern(regexp = "^(\\+34|0034|34)?[67]\\d{8}$")
    private String telefono;

    @NotBlank
    private String direccion;

    @NotNull
    private Long localidadId;
}
