package com.mwd.cementerio.dto.ayuntamiento;

import com.mwd.cementerio.dto.user.UserResponseDTO;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AyuntamientoResponseDTO extends UserResponseDTO {
    private String nombre;
    private String telefono;
    private String direccion;
    private String foto;
    private String localidadNombre;
    private String localidadId;
}