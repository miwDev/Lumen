package com.mwd.cementerio.dto.ayuntamiento;

import com.mwd.cementerio.dto.user.UserRequestDTO;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AyuntamientoRequestDTO extends UserRequestDTO {
    @NotBlank
    private String nombre;

    @NotBlank
    @Pattern(regexp = "^(\\+34|0034|34)?[6789]\\d{8}$")
    private String telefono;

    @NotBlank
    private String direccion;

    @NotNull
    private Long localidadId;

    private String foto;
}
