package com.mwd.cementerio.dto.cliente;


import com.mwd.cementerio.dto.user.UserRequestDTO;
import com.mwd.cementerio.dto.user.UserResponseDTO;
import jakarta.persistence.Column;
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
    @Column(nullable = false)
    @NotBlank
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String nombre;

    @Column(nullable = false)
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String apellidos;

    @Column(nullable = false)
    @NotBlank
    @Pattern(
            regexp = "^(\\+34|0034|34)?[67]\\d{8}$",
            message = "Número de teléfono inválido"
    )
    private String telefono;

    @Column(nullable = false, unique = true)
    //@validaDni #TODO
    private String dni;
}
