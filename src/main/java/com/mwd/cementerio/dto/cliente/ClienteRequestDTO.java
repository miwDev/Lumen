package com.mwd.cementerio.dto.cliente;

import com.mwd.cementerio.dto.user.UserRequestDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ClienteRequestDTO extends UserRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @NotBlank(message = "La dirección es obligatoria")
    private String direccion;

    @NotBlank(message = "El DNI/NIE es obligatorio")
    @Pattern(
            regexp = "^([0-9]{8}[A-Z])|[XYZ][0-9]{7}[A-Z]$",
            message = "Formato de DNI o NIE inválido (ej: 12345678A o X1234567A)"
    )
    private String dni;
}