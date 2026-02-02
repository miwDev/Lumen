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
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "Los apellidos deben empezar con mayúscula y contener solo letras y espacios"
    )
    private String apellidos;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(
            regexp = "^(\\+34|0034|34)?[6789]\\d{8}$",
            message = "Número de teléfono inválido (debe ser un número español válido)"
    )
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