package com.mwd.cementerio.dto.difunto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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

    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-zA-Z0-9áéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-zA-Z0-9áéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras, números y espacios"
    )
    private String mensaje;

    @Column(nullable = false)
    @Min(1900)
    //@Present Validar que <= 2026 #TODO
    private int nacimientoYear;

    @Column(nullable = false)
    @Min(0)
    //@Present Validar que <= 2026 #TODO
    private int defuncionYear;

    @Column(nullable = false)
    @NotNull
    private LocalDate fechaEntierro;

}
