package com.mwd.cementerio.dto.difunto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DifuntoRequestDTO {

    @NotBlank
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String nombre;

    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String apellidos;

    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ].*$",
            message = "El mensaje debe empezar con mayúscula"
    )
    private String mensaje;
    
    @Past
    private LocalDate fechaNacimiento;

    @PastOrPresent
    private LocalDate fechaDefuncion;

    private LocalDate fechaEntierro;

    @NotNull
    private Long parcelaId;

}
