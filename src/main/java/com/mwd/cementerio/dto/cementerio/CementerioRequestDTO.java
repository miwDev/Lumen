package com.mwd.cementerio.dto.cementerio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CementerioRequestDTO {

    @NotBlank
    private String nombre;

    @NotBlank
    @Pattern(regexp = "^(\\+34|0034|34)?[67]\\d{8}$")
    private String telefono;

    @NotBlank
    private String direccion;

    private String mapaUrl;

    @NotNull(message = "El cementerio debe pertenecer a un ayuntamiento")
    private Long ayuntamientoId;


}
